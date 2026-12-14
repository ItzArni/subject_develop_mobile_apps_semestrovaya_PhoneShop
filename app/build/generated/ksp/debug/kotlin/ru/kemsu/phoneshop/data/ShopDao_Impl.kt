package ru.kemsu.phoneshop.`data`

import androidx.room.EntityDeleteOrUpdateAdapter
import androidx.room.EntityInsertAdapter
import androidx.room.EntityUpsertAdapter
import androidx.room.RoomDatabase
import androidx.room.coroutines.createFlow
import androidx.room.util.appendPlaceholders
import androidx.room.util.getColumnIndexOrThrow
import androidx.room.util.performSuspending
import androidx.sqlite.SQLiteStatement
import javax.`annotation`.processing.Generated
import kotlin.Double
import kotlin.Int
import kotlin.Long
import kotlin.String
import kotlin.Suppress
import kotlin.Unit
import kotlin.collections.List
import kotlin.collections.MutableList
import kotlin.collections.mutableListOf
import kotlin.reflect.KClass
import kotlin.text.StringBuilder
import kotlinx.coroutines.flow.Flow

@Generated(value = ["androidx.room.RoomProcessor"])
@Suppress(names = ["UNCHECKED_CAST", "DEPRECATION", "REDUNDANT_PROJECTION", "REMOVAL"])
public class ShopDao_Impl(
  __db: RoomDatabase,
) : ShopDao {
  private val __db: RoomDatabase

  private val __insertAdapterOfReceipt: EntityInsertAdapter<Receipt>

  private val __upsertAdapterOfPhone: EntityUpsertAdapter<Phone>

  private val __upsertAdapterOfBasket: EntityUpsertAdapter<Basket>
  init {
    this.__db = __db
    this.__insertAdapterOfReceipt = object : EntityInsertAdapter<Receipt>() {
      protected override fun createQuery(): String =
          "INSERT OR ABORT INTO `Receipt` (`id`,`created`,`items`,`total`) VALUES (nullif(?, 0),?,?,?)"

      protected override fun bind(statement: SQLiteStatement, entity: Receipt) {
        statement.bindLong(1, entity.id)
        statement.bindLong(2, entity.created)
        statement.bindText(3, entity.items)
        statement.bindLong(4, entity.total)
      }
    }
    this.__upsertAdapterOfPhone = EntityUpsertAdapter<Phone>(object : EntityInsertAdapter<Phone>() {
      protected override fun createQuery(): String =
          "INSERT INTO `Phone` (`id`,`title`,`brand`,`description`,`cents`,`stock`,`rating`,`thumbnail`) VALUES (?,?,?,?,?,?,?,?)"

      protected override fun bind(statement: SQLiteStatement, entity: Phone) {
        statement.bindLong(1, entity.id.toLong())
        statement.bindText(2, entity.title)
        statement.bindText(3, entity.brand)
        statement.bindText(4, entity.description)
        statement.bindLong(5, entity.cents)
        statement.bindLong(6, entity.stock.toLong())
        statement.bindDouble(7, entity.rating)
        statement.bindText(8, entity.thumbnail)
      }
    }, object : EntityDeleteOrUpdateAdapter<Phone>() {
      protected override fun createQuery(): String =
          "UPDATE `Phone` SET `id` = ?,`title` = ?,`brand` = ?,`description` = ?,`cents` = ?,`stock` = ?,`rating` = ?,`thumbnail` = ? WHERE `id` = ?"

      protected override fun bind(statement: SQLiteStatement, entity: Phone) {
        statement.bindLong(1, entity.id.toLong())
        statement.bindText(2, entity.title)
        statement.bindText(3, entity.brand)
        statement.bindText(4, entity.description)
        statement.bindLong(5, entity.cents)
        statement.bindLong(6, entity.stock.toLong())
        statement.bindDouble(7, entity.rating)
        statement.bindText(8, entity.thumbnail)
        statement.bindLong(9, entity.id.toLong())
      }
    })
    this.__upsertAdapterOfBasket = EntityUpsertAdapter<Basket>(object :
        EntityInsertAdapter<Basket>() {
      protected override fun createQuery(): String =
          "INSERT INTO `Basket` (`phoneId`,`quantity`) VALUES (?,?)"

      protected override fun bind(statement: SQLiteStatement, entity: Basket) {
        statement.bindLong(1, entity.phoneId.toLong())
        statement.bindLong(2, entity.quantity.toLong())
      }
    }, object : EntityDeleteOrUpdateAdapter<Basket>() {
      protected override fun createQuery(): String =
          "UPDATE `Basket` SET `phoneId` = ?,`quantity` = ? WHERE `phoneId` = ?"

      protected override fun bind(statement: SQLiteStatement, entity: Basket) {
        statement.bindLong(1, entity.phoneId.toLong())
        statement.bindLong(2, entity.quantity.toLong())
        statement.bindLong(3, entity.phoneId.toLong())
      }
    })
  }

  public override suspend fun insert(receipt: Receipt): Unit = performSuspending(__db, false, true)
      { _connection ->
    __insertAdapterOfReceipt.insert(_connection, receipt)
  }

  public override suspend fun upsert(phones: List<Phone>): Unit = performSuspending(__db, false,
      true) { _connection ->
    __upsertAdapterOfPhone.upsert(_connection, phones)
  }

  public override suspend fun put(row: Basket): Unit = performSuspending(__db, false, true) {
      _connection ->
    __upsertAdapterOfBasket.upsert(_connection, row)
  }

  public override fun observe(): Flow<List<Line>> {
    val _sql: String =
        "SELECT Phone.*, COALESCE(quantity,0) AS quantity FROM Phone LEFT JOIN Basket ON Phone.id = Basket.phoneId ORDER BY rating DESC, id"
    return createFlow(__db, false, arrayOf("Phone", "Basket")) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfTitle: Int = getColumnIndexOrThrow(_stmt, "title")
        val _columnIndexOfBrand: Int = getColumnIndexOrThrow(_stmt, "brand")
        val _columnIndexOfDescription: Int = getColumnIndexOrThrow(_stmt, "description")
        val _columnIndexOfCents: Int = getColumnIndexOrThrow(_stmt, "cents")
        val _columnIndexOfStock: Int = getColumnIndexOrThrow(_stmt, "stock")
        val _columnIndexOfRating: Int = getColumnIndexOrThrow(_stmt, "rating")
        val _columnIndexOfThumbnail: Int = getColumnIndexOrThrow(_stmt, "thumbnail")
        val _columnIndexOfQuantity: Int = getColumnIndexOrThrow(_stmt, "quantity")
        val _result: MutableList<Line> = mutableListOf()
        while (_stmt.step()) {
          val _item: Line
          val _tmpQuantity: Int
          _tmpQuantity = _stmt.getLong(_columnIndexOfQuantity).toInt()
          val _tmpPhone: Phone
          val _tmpId: Int
          _tmpId = _stmt.getLong(_columnIndexOfId).toInt()
          val _tmpTitle: String
          _tmpTitle = _stmt.getText(_columnIndexOfTitle)
          val _tmpBrand: String
          _tmpBrand = _stmt.getText(_columnIndexOfBrand)
          val _tmpDescription: String
          _tmpDescription = _stmt.getText(_columnIndexOfDescription)
          val _tmpCents: Long
          _tmpCents = _stmt.getLong(_columnIndexOfCents)
          val _tmpStock: Int
          _tmpStock = _stmt.getLong(_columnIndexOfStock).toInt()
          val _tmpRating: Double
          _tmpRating = _stmt.getDouble(_columnIndexOfRating)
          val _tmpThumbnail: String
          _tmpThumbnail = _stmt.getText(_columnIndexOfThumbnail)
          _tmpPhone =
              Phone(_tmpId,_tmpTitle,_tmpBrand,_tmpDescription,_tmpCents,_tmpStock,_tmpRating,_tmpThumbnail)
          _item = Line(_tmpPhone,_tmpQuantity)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override fun history(): Flow<List<Receipt>> {
    val _sql: String = "SELECT * FROM Receipt ORDER BY id DESC"
    return createFlow(__db, false, arrayOf("Receipt")) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfCreated: Int = getColumnIndexOrThrow(_stmt, "created")
        val _columnIndexOfItems: Int = getColumnIndexOrThrow(_stmt, "items")
        val _columnIndexOfTotal: Int = getColumnIndexOrThrow(_stmt, "total")
        val _result: MutableList<Receipt> = mutableListOf()
        while (_stmt.step()) {
          val _item: Receipt
          val _tmpId: Long
          _tmpId = _stmt.getLong(_columnIndexOfId)
          val _tmpCreated: Long
          _tmpCreated = _stmt.getLong(_columnIndexOfCreated)
          val _tmpItems: String
          _tmpItems = _stmt.getText(_columnIndexOfItems)
          val _tmpTotal: Long
          _tmpTotal = _stmt.getLong(_columnIndexOfTotal)
          _item = Receipt(_tmpId,_tmpCreated,_tmpItems,_tmpTotal)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun basket(): List<Line> {
    val _sql: String =
        "SELECT Phone.*, quantity FROM Phone JOIN Basket ON Phone.id = Basket.phoneId"
    return performSuspending(__db, true, false) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfTitle: Int = getColumnIndexOrThrow(_stmt, "title")
        val _columnIndexOfBrand: Int = getColumnIndexOrThrow(_stmt, "brand")
        val _columnIndexOfDescription: Int = getColumnIndexOrThrow(_stmt, "description")
        val _columnIndexOfCents: Int = getColumnIndexOrThrow(_stmt, "cents")
        val _columnIndexOfStock: Int = getColumnIndexOrThrow(_stmt, "stock")
        val _columnIndexOfRating: Int = getColumnIndexOrThrow(_stmt, "rating")
        val _columnIndexOfThumbnail: Int = getColumnIndexOrThrow(_stmt, "thumbnail")
        val _columnIndexOfQuantity: Int = getColumnIndexOrThrow(_stmt, "quantity")
        val _result: MutableList<Line> = mutableListOf()
        while (_stmt.step()) {
          val _item: Line
          val _tmpQuantity: Int
          _tmpQuantity = _stmt.getLong(_columnIndexOfQuantity).toInt()
          val _tmpPhone: Phone
          val _tmpId: Int
          _tmpId = _stmt.getLong(_columnIndexOfId).toInt()
          val _tmpTitle: String
          _tmpTitle = _stmt.getText(_columnIndexOfTitle)
          val _tmpBrand: String
          _tmpBrand = _stmt.getText(_columnIndexOfBrand)
          val _tmpDescription: String
          _tmpDescription = _stmt.getText(_columnIndexOfDescription)
          val _tmpCents: Long
          _tmpCents = _stmt.getLong(_columnIndexOfCents)
          val _tmpStock: Int
          _tmpStock = _stmt.getLong(_columnIndexOfStock).toInt()
          val _tmpRating: Double
          _tmpRating = _stmt.getDouble(_columnIndexOfRating)
          val _tmpThumbnail: String
          _tmpThumbnail = _stmt.getText(_columnIndexOfThumbnail)
          _tmpPhone =
              Phone(_tmpId,_tmpTitle,_tmpBrand,_tmpDescription,_tmpCents,_tmpStock,_tmpRating,_tmpThumbnail)
          _item = Line(_tmpPhone,_tmpQuantity)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun phone(id: Int): Phone? {
    val _sql: String = "SELECT * FROM Phone WHERE id = ?"
    return performSuspending(__db, true, false) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindLong(_argIndex, id.toLong())
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfTitle: Int = getColumnIndexOrThrow(_stmt, "title")
        val _columnIndexOfBrand: Int = getColumnIndexOrThrow(_stmt, "brand")
        val _columnIndexOfDescription: Int = getColumnIndexOrThrow(_stmt, "description")
        val _columnIndexOfCents: Int = getColumnIndexOrThrow(_stmt, "cents")
        val _columnIndexOfStock: Int = getColumnIndexOrThrow(_stmt, "stock")
        val _columnIndexOfRating: Int = getColumnIndexOrThrow(_stmt, "rating")
        val _columnIndexOfThumbnail: Int = getColumnIndexOrThrow(_stmt, "thumbnail")
        val _result: Phone?
        if (_stmt.step()) {
          val _tmpId: Int
          _tmpId = _stmt.getLong(_columnIndexOfId).toInt()
          val _tmpTitle: String
          _tmpTitle = _stmt.getText(_columnIndexOfTitle)
          val _tmpBrand: String
          _tmpBrand = _stmt.getText(_columnIndexOfBrand)
          val _tmpDescription: String
          _tmpDescription = _stmt.getText(_columnIndexOfDescription)
          val _tmpCents: Long
          _tmpCents = _stmt.getLong(_columnIndexOfCents)
          val _tmpStock: Int
          _tmpStock = _stmt.getLong(_columnIndexOfStock).toInt()
          val _tmpRating: Double
          _tmpRating = _stmt.getDouble(_columnIndexOfRating)
          val _tmpThumbnail: String
          _tmpThumbnail = _stmt.getText(_columnIndexOfThumbnail)
          _result =
              Phone(_tmpId,_tmpTitle,_tmpBrand,_tmpDescription,_tmpCents,_tmpStock,_tmpRating,_tmpThumbnail)
        } else {
          _result = null
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun count(id: Int): Int? {
    val _sql: String = "SELECT quantity FROM Basket WHERE phoneId = ?"
    return performSuspending(__db, true, false) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindLong(_argIndex, id.toLong())
        val _result: Int?
        if (_stmt.step()) {
          if (_stmt.isNull(0)) {
            _result = null
          } else {
            _result = _stmt.getLong(0).toInt()
          }
        } else {
          _result = null
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun remove(id: Int) {
    val _sql: String = "DELETE FROM Basket WHERE phoneId = ?"
    return performSuspending(__db, false, true) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindLong(_argIndex, id.toLong())
        _stmt.step()
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun clear() {
    val _sql: String = "DELETE FROM Basket"
    return performSuspending(__db, false, true) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        _stmt.step()
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun prune(ids: List<Int>) {
    val _stringBuilder: StringBuilder = StringBuilder()
    _stringBuilder.append("DELETE FROM Phone WHERE id NOT IN (")
    val _inputSize: Int = ids.size
    appendPlaceholders(_stringBuilder, _inputSize)
    _stringBuilder.append(") AND id NOT IN (SELECT phoneId FROM Basket)")
    val _sql: String = _stringBuilder.toString()
    return performSuspending(__db, false, true) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        for (_item: Int in ids) {
          _stmt.bindLong(_argIndex, _item.toLong())
          _argIndex++
        }
        _stmt.step()
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun markUnavailable(ids: List<Int>) {
    val _stringBuilder: StringBuilder = StringBuilder()
    _stringBuilder.append("UPDATE Phone SET stock = 0 WHERE id NOT IN (")
    val _inputSize: Int = ids.size
    appendPlaceholders(_stringBuilder, _inputSize)
    _stringBuilder.append(")")
    val _sql: String = _stringBuilder.toString()
    return performSuspending(__db, false, true) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        for (_item: Int in ids) {
          _stmt.bindLong(_argIndex, _item.toLong())
          _argIndex++
        }
        _stmt.step()
      } finally {
        _stmt.close()
      }
    }
  }

  public companion object {
    public fun getRequiredConverters(): List<KClass<*>> = emptyList()
  }
}
