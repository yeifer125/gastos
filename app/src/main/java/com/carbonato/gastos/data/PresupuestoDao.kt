package com.carbonato.gastos.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query

@Dao
interface PresupuestoDao {

    @Query("SELECT * FROM Presupuesto WHERE mes = :mes LIMIT 1")
    suspend fun getPresupuesto(mes: String): Presupuesto?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrUpdate(presupuesto: Presupuesto)
}
