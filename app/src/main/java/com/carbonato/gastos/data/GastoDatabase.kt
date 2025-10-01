package com.carbonato.gastos.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(entities = [Gasto::class, Presupuesto::class], version = 1)
abstract class GastoDatabase : RoomDatabase() {

    abstract fun gastoDao(): GastoDao
    abstract fun presupuestoDao(): PresupuestoDao

    companion object {
        @Volatile
        private var INSTANCE: GastoDatabase? = null

        fun getDatabase(context: Context): GastoDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    GastoDatabase::class.java,
                    "gastos-db"
                ).build()
                INSTANCE = instance
                instance
            }
        }
    }
}
