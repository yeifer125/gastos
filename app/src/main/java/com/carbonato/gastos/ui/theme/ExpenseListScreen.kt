package com.carbonato.gastos.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.carbonato.gastos.data.Gasto
import com.carbonato.gastos.data.GastoDao
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun ExpenseListScreen(gastoDao: GastoDao) {
    var expenses by remember { mutableStateOf(listOf<Gasto>()) }
    val scope = rememberCoroutineScope()
    val formatter = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault())

    LaunchedEffect(Unit) { expenses = gastoDao.getAll() }

    LazyColumn {
        items(expenses) { gasto ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(8.dp)
                    .clickable {
                        // Aquí puedes abrir un diálogo para editar/eliminar
                    },
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("${gasto.cantidad} - ${gasto.categoria}")
                Text(formatter.format(Date(gasto.fecha)))
            }
        }
    }
}
