package com.carbonato.gastos.ui.theme

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.carbonato.gastos.data.GastoDao
import com.carbonato.gastos.data.PresupuestoDao
import com.carbonato.gastos.data.Presupuesto
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun SummaryScreen(gastoDao: GastoDao, presupuestoDao: PresupuestoDao) {
    var expenses by remember { mutableStateOf(listOf<com.carbonato.gastos.data.Gasto>()) }
    var presupuesto by remember { mutableStateOf(0.0) }
    val mes = SimpleDateFormat("yyyy-MM").format(Date())
    val scope = rememberCoroutineScope()
    var newPresupuesto by remember { mutableStateOf("") }

    // Cargar gastos y presupuesto al iniciar
    LaunchedEffect(Unit) {
        expenses = gastoDao.getByMonth(mes)
        presupuesto = presupuestoDao.getPresupuesto(mes)?.monto ?: 0.0
    }

    val total = expenses.sumOf { it.cantidad }
    val byCategory = expenses.groupBy { it.categoria }
        .mapValues { it.value.sumOf { g -> g.cantidad } }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {

        // Encabezado
        Column {
            Text("Resumen", style = MaterialTheme.typography.titleLarge)
            Spacer(modifier = Modifier.height(4.dp))
            Text("Mes: $mes", style = MaterialTheme.typography.bodyMedium)
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Totales
        Text("Total gastado: $total")
        if (presupuesto > 0) {
            val porcentaje = (total / presupuesto * 100).toInt()
            val color = if (porcentaje > 100) Color.Red else MaterialTheme.colorScheme.primary
            Text("Presupuesto: $presupuesto")
            Text("Porcentaje usado: $porcentaje%", color = color)
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Gastos por categoría scrollable
        Text("Gastos por categoría:", style = MaterialTheme.typography.titleMedium)
        Spacer(modifier = Modifier.height(4.dp))
        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = 200.dp)
        ) {
            items(byCategory.toList()) { (cat, suma) ->
                Text("$cat: $suma")
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Nuevo presupuesto
        OutlinedTextField(
            value = newPresupuesto,
            onValueChange = { newPresupuesto = it },
            label = { Text("Nuevo presupuesto") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(8.dp))

        Button(
            onClick = {
                val monto = newPresupuesto.toDoubleOrNull()
                if (monto != null) {
                    scope.launch {
                        // Guardar o actualizar presupuesto en la base de datos
                        presupuestoDao.insertOrUpdate(Presupuesto(mes = mes, monto = monto))
                        // Actualizar estado local
                        presupuesto = monto
                        newPresupuesto = ""
                    }
                }
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Guardar Presupuesto")
        }
    }
}
