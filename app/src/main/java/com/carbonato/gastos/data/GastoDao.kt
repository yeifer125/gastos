package com.carbonato.gastos.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Delete
import androidx.room.Update

@Dao
interface GastoDao {
    @Insert
    suspend fun insert(gasto: Gasto)

    @Update
    suspend fun update(gasto: Gasto) // <<<< Método para actualizar un gasto

    @Query("SELECT * FROM Gasto")
    suspend fun getAll(): List<Gasto>

    @Query("SELECT * FROM Gasto WHERE strftime('%Y-%m', datetime(fecha / 1000, 'unixepoch')) = :mes")
    suspend fun getByMonth(mes: String): List<Gasto>

    @Query("DELETE FROM Gasto")
    suspend fun clearAll()

    // ✅ Método para eliminar un gasto específico
    @Delete
    suspend fun delete(gasto: Gasto)
}
