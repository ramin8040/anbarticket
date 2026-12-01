package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [
        WarehouseEntity::class,
        RowEntity::class,
        PalletEntity::class,
        CartonEntity::class,
        TicketPhotoEntity::class,
        CloudSyncedObjectEntity::class,
    ],
    version = 5,
    exportSchema = false,
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun warehouseDao(): WarehouseDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        private val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE ticket_photos ADD COLUMN note TEXT NOT NULL DEFAULT ''")
            }
        }

        private val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `cloud_synced_objects` (
                        `photoId` INTEGER NOT NULL,
                        `objectKey` TEXT NOT NULL,
                        `fileSizeBytes` INTEGER NOT NULL,
                        `syncedAt` INTEGER NOT NULL,
                        PRIMARY KEY(`photoId`),
                        FOREIGN KEY(`photoId`) REFERENCES `ticket_photos`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE
                    )
                    """.trimIndent(),
                )
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_cloud_synced_objects_photoId` ON `cloud_synced_objects` (`photoId`)")
            }
        }

        private val MIGRATION_3_4 = object : Migration(3, 4) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE warehouses ADD COLUMN hasRacks INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE warehouses ADD COLUMN defaultShelfLevels INTEGER NOT NULL DEFAULT 4")
                db.execSQL("ALTER TABLE rows ADD COLUMN levelCount INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE pallets ADD COLUMN shelfLevel INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE pallets ADD COLUMN shelfSide TEXT NOT NULL DEFAULT ''")
            }
        }

        private val MIGRATION_4_5 = object : Migration(4, 5) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE warehouses ADD COLUMN defaultBayCount INTEGER NOT NULL DEFAULT 7")
                db.execSQL("ALTER TABLE rows ADD COLUMN bayCount INTEGER NOT NULL DEFAULT 7")
                db.execSQL("UPDATE rows SET bayCount = 0 WHERE levelCount = 0")
                db.execSQL("ALTER TABLE pallets ADD COLUMN shelfPosition INTEGER NOT NULL DEFAULT 0")
            }
        }

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "anbar_ticket_db",
                )
                    .addMigrations(MIGRATION_1_2, MIGRATION_2_3, MIGRATION_3_4, MIGRATION_4_5)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
