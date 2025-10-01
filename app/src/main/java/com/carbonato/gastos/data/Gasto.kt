package com.carbonato.gastos.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity
data class Gasto(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val cantidad: Double,  // <- debe ser Double
    val categoria: String,
    val descripcion: String?,
    val fecha: Long
)
