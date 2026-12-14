package ru.kemsu.phoneshop

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.*
import org.junit.Assert.*
import ru.kemsu.phoneshop.data.*
import java.io.IOException

class ShopTest {
    private val context = ApplicationProvider.getApplicationContext<Context>()
    private val file = "test-${System.nanoTime()}.db"
    private fun open() = Room.databaseBuilder(context, ShopDatabase::class.java, file).build()
    private var db = open()
    private var online = true
    private var product = ProductDto(1, "Phone", "Brand", "Demo", 19.99, 2, 4.7, "")
    private val api = object : ShopApi {
        override suspend fun phones(): ResponsePage {
            if (!online) throw IOException()
            return ResponsePage(listOf(product))
        }
    }
    private var shop = ShopRepository(db, api)

    @After fun close() {
        db.close()
        context.deleteDatabase(file)
    }

    @Test fun offlineRestartAndRetry() = runBlocking {
        shop.refresh()
        shop.change(1, 1)
        db.close()
        db = open()
        online = false
        shop = ShopRepository(db, api)
        shop.refresh()
        assertTrue(shop.sync.value is Sync.Failure)
        assertEquals(1, shop.catalog.first().single().quantity)
        assertEquals(1999L, shop.catalog.first().single().phone.cents)
        online = true
        product = product.copy(price = 24.00)
        shop.refresh()
        assertEquals(2400L, shop.catalog.first().single().phone.cents)
        assertEquals(1, shop.catalog.first().single().quantity)
    }

    @Test fun stockAndReceipt() = runBlocking {
        shop.refresh()
        repeat(3) { shop.change(1, 1) }
        val lines = shop.catalog.first()
        assertEquals(2, lines.single().quantity)
        shop.checkout(lines)
        assertEquals(3998L, shop.history.first().single().total)
        assertEquals(0, shop.catalog.first().single().quantity)
        assertTrue(runCatching { shop.checkout(lines) }.isFailure)
        assertEquals(1, shop.history.first().size)
    }

    @Test fun stalePriceDoesNotCreateOrder() = runBlocking {
        shop.refresh()
        shop.change(1, 1)
        val old = shop.catalog.first()
        product = product.copy(price = 35.0)
        shop.refresh()
        assertTrue(runCatching { shop.checkout(old) }.isFailure)
        assertTrue(shop.history.first().isEmpty())
        assertEquals(1, shop.catalog.first().single().quantity)
    }
}
