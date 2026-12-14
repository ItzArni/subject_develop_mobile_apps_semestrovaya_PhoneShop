package ru.kemsu.phoneshop.data

import androidx.room.*
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.serialization.Serializable
import retrofit2.http.GET
import java.io.IOException
import kotlin.math.roundToLong

@Serializable
data class ResponsePage(val products: List<ProductDto>)

@Serializable
data class ProductDto(
    val id: Int, val title: String, val brand: String, val description: String,
    val price: Double, val stock: Int, val rating: Double, val thumbnail: String
) {
    fun toPhone(): Phone {
        require(id > 0 && title.isNotBlank() && price in 0.01..1000000.0 && stock >= 0)
        return Phone(id, title, brand, description, (price * 100).roundToLong(), stock, rating, thumbnail)
    }
}

interface ShopApi {
    @GET("products/category/smartphones")
    suspend fun phones(): ResponsePage
}

@Entity
data class Phone(
    @PrimaryKey val id: Int, val title: String, val brand: String, val description: String,
    val cents: Long, val stock: Int, val rating: Double, val thumbnail: String
)

@Entity
data class Basket(@PrimaryKey val phoneId: Int, val quantity: Int)

data class Line(@Embedded val phone: Phone, val quantity: Int)

@Entity
data class Receipt(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val created: Long, val items: String, val total: Long
)

@Dao
interface ShopDao {
    @Query("SELECT Phone.*, COALESCE(quantity,0) AS quantity FROM Phone LEFT JOIN Basket ON Phone.id = Basket.phoneId ORDER BY rating DESC, id")
    fun observe(): Flow<List<Line>>

    @Query("SELECT * FROM Receipt ORDER BY id DESC")
    fun history(): Flow<List<Receipt>>

    @Query("SELECT Phone.*, quantity FROM Phone JOIN Basket ON Phone.id = Basket.phoneId")
    suspend fun basket(): List<Line>

    @Query("SELECT * FROM Phone WHERE id = :id")
    suspend fun phone(id: Int): Phone?

    @Query("SELECT quantity FROM Basket WHERE phoneId = :id")
    suspend fun count(id: Int): Int?

    @Upsert suspend fun upsert(phones: List<Phone>)
    @Upsert suspend fun put(row: Basket)
    @Insert suspend fun insert(receipt: Receipt)
    @Query("DELETE FROM Basket WHERE phoneId = :id") suspend fun remove(id: Int)
    @Query("DELETE FROM Basket") suspend fun clear()
    @Query("DELETE FROM Phone WHERE id NOT IN (:ids) AND id NOT IN (SELECT phoneId FROM Basket)")
    suspend fun prune(ids: List<Int>)
    @Query("UPDATE Phone SET stock = 0 WHERE id NOT IN (:ids)")
    suspend fun markUnavailable(ids: List<Int>)
}

@Database(entities = [Phone::class, Basket::class, Receipt::class], version = 1)
abstract class ShopDatabase : RoomDatabase() {
    abstract fun shop(): ShopDao
}

sealed interface Sync {
    data object Loading : Sync
    data object Ready : Sync
    data class Failure(val message: String) : Sync
}

class ShopRepository(private val db: ShopDatabase, private val api: ShopApi) {
    private val dao = db.shop()
    val catalog = dao.observe()
    val history = dao.history()
    private val status = MutableStateFlow<Sync>(Sync.Loading)
    val sync = status.asStateFlow()
    private val refreshLock = Mutex()

    // Экраны постоянно читают Room. Ошибка сети не стирает последнюю копию.
    suspend fun refresh() = refreshLock.withLock {
        status.value = Sync.Loading
        status.value = try {
            val phones = api.phones().products.map { it.toPhone() }
            require(phones.isNotEmpty() && phones.distinctBy { it.id }.size == phones.size)
            val ids = phones.map { it.id }
            db.withTransaction {
                dao.upsert(phones)
                dao.prune(ids)
                dao.markUnavailable(ids)
            }
            Sync.Ready
        } catch (e: CancellationException) {
            throw e
        } catch (e: IOException) {
            Sync.Failure("Нет связи с магазином")
        } catch (e: Exception) {
            Sync.Failure("Не удалось обновить каталог")
        }
    }

    suspend fun change(id: Int, delta: Int) = db.withTransaction {
        val phone = dao.phone(id) ?: return@withTransaction
        val quantity = (dao.count(id) ?: 0) + delta
        when {
            quantity <= 0 -> dao.remove(id)
            quantity <= phone.stock || delta < 0 -> dao.put(Basket(id, quantity))
        }
    }

    // Снимок цен и очистка корзины выполняются одной транзакцией.
    suspend fun checkout(expected: List<Line>) = db.withTransaction {
        val lines = dao.basket()
        check(lines.isNotEmpty() && lines.toSet() == expected.toSet())
        check(lines.all { it.quantity in 1..it.phone.stock })
        dao.insert(Receipt(
            created = System.currentTimeMillis(),
            items = lines.joinToString("\n") { "${it.phone.title} × ${it.quantity}" },
            total = lines.sumOf { it.phone.cents * it.quantity }
        ))
        dao.clear()
    }
}
