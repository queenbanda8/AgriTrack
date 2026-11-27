package com.example.myapplication.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [SeasonEntity::class, ExpenseEntity::class, HarvestEntity::class, SaleEntity::class],
    version = 3,
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun seasonDao(): SeasonDao
    abstract fun expenseDao(): ExpenseDao
    abstract fun harvestDao(): HarvestDao
    abstract fun saleDao(): SaleDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE expenses ADD COLUMN labourType TEXT DEFAULT NULL")
                db.execSQL("ALTER TABLE expenses ADD COLUMN numberOfPeople INTEGER DEFAULT NULL")
                db.execSQL("ALTER TABLE expenses ADD COLUMN amountPerPerson REAL DEFAULT NULL")
            }
        }

        val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE expenses ADD COLUMN numberOfPickups INTEGER DEFAULT NULL")
                db.execSQL("ALTER TABLE expenses ADD COLUMN costPerPickup REAL DEFAULT NULL")
                db.execSQL("ALTER TABLE expenses ADD COLUMN numberOfTons REAL DEFAULT NULL")
                db.execSQL("ALTER TABLE expenses ADD COLUMN costPerTon REAL DEFAULT NULL")
            }
        }

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "agritrack_database"
                )
                    .addMigrations(MIGRATION_1_2, MIGRATION_2_3)
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
