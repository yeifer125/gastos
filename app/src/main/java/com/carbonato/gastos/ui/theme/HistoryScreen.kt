package com.carbonato.gastos.ui.theme

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.carbonato.gastos.data.Gasto
import com.carbonato.gastos.data.GastoDao
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Menu

@Composable
fun HistoryScreen(gastoDao: GastoDao) {
    var gastos by remember { mutableStateOf(listOf<Gasto>()) }
    val scope = rememberCoroutineScope()

    // Estado para edición
    var gastoEditar by remember { mutableStateOf<Gasto?>(null) }
    var showDialog by remember { mutableStateOf(false) }

    // Estado para el panel de configuración
    var showMenu by remember { mutableStateOf(false) }

    // Carga inicial de gastos
    LaunchedEffect(Unit) {
        gastos = gastoDao.getAll()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .background(MaterialTheme.colorScheme.background)
    ) {
        // Encabezado con título y botón de configuración
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                "Historial de Gastos",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onBackground
            )

            Box {
                IconButton(onClick = { showMenu = true }) {
                    Icon(
                        Icons.Default.Menu,
                        contentDescription = "Configuración",
                        tint = MaterialTheme.colorScheme.onBackground
                    )
                }

                DropdownMenu(
                    expanded = showMenu,
                    onDismissRequest = { showMenu = false }
                ) {
                    DropdownMenuItem(
                        text = { Text("Opción 1") },
                        onClick = { showMenu = false }
                    )
                    DropdownMenuItem(
                        text = { Text("Opción 2") },
                        onClick = { showMenu = false }
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Lista scrollable de gastos
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(gastos, key = { it.id }) { gasto ->
                val fechaFormateada = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault())
                    .format(Date(gasto.fecha))

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
                ) {
                    Column(modifier = Modifier.padding(8.dp)) {
                        Text("Categoría: ${gasto.categoria}", style = MaterialTheme.typography.titleMedium)
                        Text("Cantidad: ${gasto.cantidad}", style = MaterialTheme.typography.bodyMedium)
                        if (!gasto.descripcion.isNullOrBlank()) {
                            Text("Descripción: ${gasto.descripcion}", style = MaterialTheme.typography.bodySmall)
                        }
                        Text("Fecha: $fechaFormateada", style = MaterialTheme.typography.bodySmall)

                        Spacer(modifier = Modifier.height(8.dp))

                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            // Botón Editar
                            Button(
                                onClick = {
                                    gastoEditar = gasto
                                    showDialog = true
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                            ) {
                                Text("Editar", color = MaterialTheme.colorScheme.onPrimary)
                            }

                            // Botón Eliminar
                            Button(
                                onClick = {
                                    scope.launch {
                                        gastoDao.delete(gasto)
                                        gastos = gastoDao.getAll()
                                    }
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                            ) {
                                Text("Eliminar", color = MaterialTheme.colorScheme.onError)
                            }
                        }
                    }
                }
            }
        }
    }

    // Diálogo de edición
    if (showDialog && gastoEditar != null) {
        var categoria by remember { mutableStateOf(gastoEditar!!.categoria) }
        var cantidad by remember { mutableStateOf(gastoEditar!!.cantidad.toString()) }
        var descripcion by remember { mutableStateOf(gastoEditar!!.descripcion ?: "") }

        AlertDialog(
            onDismissRequest = { showDialog = false },
            title = { Text("Editar Gasto") },
            text = {
                Column {
                    OutlinedTextField(
                        value = categoria,
                        onValueChange = { categoria = it },
                        label = { Text("Categoría") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = cantidad,
                        onValueChange = { cantidad = it },
                        label = { Text("Cantidad") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = descripcion,
                        onValueChange = { descripcion = it },
                        label = { Text("Descripción") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(onClick = {
                    val nuevaCantidad = cantidad.toDoubleOrNull()
                    if (nuevaCantidad != null) {
                        scope.launch {
                            gastoDao.update(
                                gastoEditar!!.copy(
                                    categoria = categoria,
                                    cantidad = nuevaCantidad,
                                    descripcion = descripcion
                                )
                            )
                            gastos = gastoDao.getAll()
                            showDialog = false
                        }
                    }
                }) {
                    Text("Guardar")
                }
            },
            dismissButton = {
                Button(onClick = { showDialog = false }) {
                    Text("Cancelar")
                }
            }
        )
    }
}
