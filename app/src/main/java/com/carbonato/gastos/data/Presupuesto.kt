package com.carbonato.gastos.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity
data class Presupuesto(
    @PrimaryKey val mes: String, // clave primaria: el mes
    val monto: Double
)
