package ru.kemsu.phoneshop.`data`

import androidx.room.InvalidationTracker
import androidx.room.RoomOpenDelegate
import androidx.room.migration.AutoMigrationSpec
import androidx.room.migration.Migration
import androidx.room.util.TableInfo
import androidx.room.util.TableInfo.Companion.read
import androidx.room.util.dropFtsSyncTriggers
import androidx.sqlite.SQLiteConnection
import androidx.sqlite.execSQL
import javax.`annotation`.processing.Generated
import kotlin.Lazy
import kotlin.String
import kotlin.Suppress
import kotlin.collections.List
import kotlin.collections.Map
import kotlin.collections.MutableList
import kotlin.collections.MutableMap
import kotlin.collections.MutableSet
import kotlin.collections.Set
import kotlin.collections.mutableListOf
import kotlin.collections.mutableMapOf
import kotlin.collections.mutableSetOf
import kotlin.reflect.KClass

@Generated(value = ["androidx.room.RoomProcessor"])
@Suppress(names = ["UNCHECKED_CAST", "DEPRECATION", "REDUNDANT_PROJECTION", "REMOVAL"])
public class ShopDatabase_Impl : ShopDatabase() {
  private val _shopDao: Lazy<ShopDao> = lazy {
    ShopDao_Impl(this)
  }

  protected override fun createOpenDelegate(): RoomOpenDelegate {
    val _openDelegate: RoomOpenDelegate = object : RoomOpenDelegate(1,
        "f1056f0291de0e3640ce4bfd29fa6440", "2e8233d09a76e1243622ee92bc26c4ab") {
      public override fun createAllTables(connection: SQLiteConnection) {
        connection.execSQL("CREATE TABLE IF NOT EXISTS `Phone` (`id` INTEGER NOT NULL, `title` TEXT NOT NULL, `brand` TEXT NOT NULL, `description` TEXT NOT NULL, `cents` INTEGER NOT NULL, `stock` INTEGER NOT NULL, `rating` REAL NOT NULL, `thumbnail` TEXT NOT NULL, PRIMARY KEY(`id`))")
        connection.execSQL("CREATE TABLE IF NOT EXISTS `Basket` (`phoneId` INTEGER NOT NULL, `quantity` INTEGER NOT NULL, PRIMARY KEY(`phoneId`))")
        connection.execSQL("CREATE TABLE IF NOT EXISTS `Receipt` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `created` INTEGER NOT NULL, `items` TEXT NOT NULL, `total` INTEGER NOT NULL)")
        connection.execSQL("CREATE TABLE IF NOT EXISTS room_master_table (id INTEGER PRIMARY KEY,identity_hash TEXT)")
        connection.execSQL("INSERT OR REPLACE INTO room_master_table (id,identity_hash) VALUES(42, 'f1056f0291de0e3640ce4bfd29fa6440')")
      }

      public override fun dropAllTables(connection: SQLiteConnection) {
        connection.execSQL("DROP TABLE IF EXISTS `Phone`")
        connection.execSQL("DROP TABLE IF EXISTS `Basket`")
        connection.execSQL("DROP TABLE IF EXISTS `Receipt`")
      }

      public override fun onCreate(connection: SQLiteConnection) {
      }

      public override fun onOpen(connection: SQLiteConnection) {
        internalInitInvalidationTracker(connection)
      }

      public override fun onPreMigrate(connection: SQLiteConnection) {
        dropFtsSyncTriggers(connection)
      }

      public override fun onPostMigrate(connection: SQLiteConnection) {
      }

      public override fun onValidateSchema(connection: SQLiteConnection):
          RoomOpenDelegate.ValidationResult {
        val _columnsPhone: MutableMap<String, TableInfo.Column> = mutableMapOf()
        _columnsPhone.put("id", TableInfo.Column("id", "INTEGER", true, 1, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsPhone.put("title", TableInfo.Column("title", "TEXT", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsPhone.put("brand", TableInfo.Column("brand", "TEXT", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsPhone.put("description", TableInfo.Column("description", "TEXT", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsPhone.put("cents", TableInfo.Column("cents", "INTEGER", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsPhone.put("stock", TableInfo.Column("stock", "INTEGER", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsPhone.put("rating", TableInfo.Column("rating", "REAL", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsPhone.put("thumbnail", TableInfo.Column("thumbnail", "TEXT", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        val _foreignKeysPhone: MutableSet<TableInfo.ForeignKey> = mutableSetOf()
        val _indicesPhone: MutableSet<TableInfo.Index> = mutableSetOf()
        val _infoPhone: TableInfo = TableInfo("Phone", _columnsPhone, _foreignKeysPhone,
            _indicesPhone)
        val _existingPhone: TableInfo = read(connection, "Phone")
        if (!_infoPhone.equals(_existingPhone)) {
          return RoomOpenDelegate.ValidationResult(false, """
              |Phone(ru.kemsu.phoneshop.data.Phone).
              | Expected:
              |""".trimMargin() + _infoPhone + """
              |
              | Found:
              |""".trimMargin() + _existingPhone)
        }
        val _columnsBasket: MutableMap<String, TableInfo.Column> = mutableMapOf()
        _columnsBasket.put("phoneId", TableInfo.Column("phoneId", "INTEGER", true, 1, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsBasket.put("quantity", TableInfo.Column("quantity", "INTEGER", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        val _foreignKeysBasket: MutableSet<TableInfo.ForeignKey> = mutableSetOf()
        val _indicesBasket: MutableSet<TableInfo.Index> = mutableSetOf()
        val _infoBasket: TableInfo = TableInfo("Basket", _columnsBasket, _foreignKeysBasket,
            _indicesBasket)
        val _existingBasket: TableInfo = read(connection, "Basket")
        if (!_infoBasket.equals(_existingBasket)) {
          return RoomOpenDelegate.ValidationResult(false, """
              |Basket(ru.kemsu.phoneshop.data.Basket).
              | Expected:
              |""".trimMargin() + _infoBasket + """
              |
              | Found:
              |""".trimMargin() + _existingBasket)
        }
        val _columnsReceipt: MutableMap<String, TableInfo.Column> = mutableMapOf()
        _columnsReceipt.put("id", TableInfo.Column("id", "INTEGER", true, 1, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsReceipt.put("created", TableInfo.Column("created", "INTEGER", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsReceipt.put("items", TableInfo.Column("items", "TEXT", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsReceipt.put("total", TableInfo.Column("total", "INTEGER", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        val _foreignKeysReceipt: MutableSet<TableInfo.ForeignKey> = mutableSetOf()
        val _indicesReceipt: MutableSet<TableInfo.Index> = mutableSetOf()
        val _infoReceipt: TableInfo = TableInfo("Receipt", _columnsReceipt, _foreignKeysReceipt,
            _indicesReceipt)
        val _existingReceipt: TableInfo = read(connection, "Receipt")
        if (!_infoReceipt.equals(_existingReceipt)) {
          return RoomOpenDelegate.ValidationResult(false, """
              |Receipt(ru.kemsu.phoneshop.data.Receipt).
              | Expected:
              |""".trimMargin() + _infoReceipt + """
              |
              | Found:
              |""".trimMargin() + _existingReceipt)
        }
        return RoomOpenDelegate.ValidationResult(true, null)
      }
    }
    return _openDelegate
  }

  protected override fun createInvalidationTracker(): InvalidationTracker {
    val _shadowTablesMap: MutableMap<String, String> = mutableMapOf()
    val _viewTables: MutableMap<String, Set<String>> = mutableMapOf()
    return InvalidationTracker(this, _shadowTablesMap, _viewTables, "Phone", "Basket", "Receipt")
  }

  public override fun clearAllTables() {
    super.performClear(false, "Phone", "Basket", "Receipt")
  }

  protected override fun getRequiredTypeConverterClasses(): Map<KClass<*>, List<KClass<*>>> {
    val _typeConvertersMap: MutableMap<KClass<*>, List<KClass<*>>> = mutableMapOf()
    _typeConvertersMap.put(ShopDao::class, ShopDao_Impl.getRequiredConverters())
    return _typeConvertersMap
  }

  public override fun getRequiredAutoMigrationSpecClasses(): Set<KClass<out AutoMigrationSpec>> {
    val _autoMigrationSpecsSet: MutableSet<KClass<out AutoMigrationSpec>> = mutableSetOf()
    return _autoMigrationSpecsSet
  }

  public override
      fun createAutoMigrations(autoMigrationSpecs: Map<KClass<out AutoMigrationSpec>, AutoMigrationSpec>):
      List<Migration> {
    val _autoMigrations: MutableList<Migration> = mutableListOf()
    return _autoMigrations
  }

  public override fun shop(): ShopDao = _shopDao.value
}
