package com.carbonato.gastos.ui.theme

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.carbonato.gastos.data.Gasto
import com.carbonato.gastos.data.GastoDao
import kotlinx.coroutines.launch

@Composable
fun AddExpenseScreen(gastoDao: GastoDao) {
    var cantidad by remember { mutableStateOf("") }
    var categoria by remember { mutableStateOf("") }
    var descripcion by remember { mutableStateOf("") }
    var gastos by remember { mutableStateOf(listOf<Gasto>()) }

    val scope = rememberCoroutineScope()

    LaunchedEffect(Unit) {
        gastos = gastoDao.getAll()
    }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        OutlinedTextField(
            value = cantidad,
            onValueChange = { cantidad = it },
            label = { Text("Cantidad") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(8.dp))

        OutlinedTextField(
            value = categoria,
            onValueChange = { categoria = it },
            label = { Text("Categoría") },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(8.dp))

        OutlinedTextField(
            value = descripcion,
            onValueChange = { descripcion = it },
            label = { Text("Descripción") },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(16.dp))

        Button(onClick = {
            val monto = cantidad.toDoubleOrNull()
            if (monto != null && categoria.isNotBlank()) {
                scope.launch {
                    val gasto = Gasto(cantidad = monto, categoria = categoria, descripcion = descripcion, fecha = System.currentTimeMillis())
                    gastoDao.insert(gasto)
                    gastos = gastoDao.getAll()
                    cantidad = ""
                    categoria = ""
                    descripcion = ""
                }
            }
        }, modifier = Modifier.fillMaxWidth()) {
            Text("Agregar Gasto")
        }

        Spacer(modifier = Modifier.height(24.dp))

        Text("Gastos existentes:", style = MaterialTheme.typography.titleMedium)
        Spacer(modifier = Modifier.height(8.dp))
        gastos.forEach { g ->
            Text("${g.categoria}: ${g.cantidad} - ${g.descripcion.orEmpty()}")
        }
    }
}
