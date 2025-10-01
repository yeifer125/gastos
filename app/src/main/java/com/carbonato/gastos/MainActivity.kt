package com.carbonato.gastos

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.carbonato.gastos.data.Gasto
import com.carbonato.gastos.data.GastoDao
import com.carbonato.gastos.data.GastoDatabase
import com.carbonato.gastos.data.PresupuestoDao
import com.carbonato.gastos.ui.theme.AddExpenseScreen
import com.carbonato.gastos.ui.theme.SummaryScreen
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import com.carbonato.gastos.ui.theme.GastosTheme
import java.util.*

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val db = GastoDatabase.getDatabase(this)

        setContent {
            GastosTheme {
                Scaffold(
                    bottomBar = { MainBottomNavigation() }
                ) { innerPadding ->
                    MainScreen(
                        modifier = Modifier.padding(innerPadding),
                        db = db
                    )
                }
            }
        }
    }
}

// ----------------------
// Pantallas disponibles
// ----------------------
sealed class Screen(val title: String, val icon: androidx.compose.ui.graphics.vector.ImageVector) {
    object Add : Screen("Agregar", Icons.Filled.Add)
    object Summary : Screen("Resumen", Icons.Filled.Menu)
    object History : Screen("Historial", Icons.Filled.List)
}

var currentScreen by mutableStateOf<Screen>(Screen.Add)

@Composable
fun MainScreen(modifier: Modifier = Modifier, db: GastoDatabase) {
    Column(modifier = modifier.fillMaxSize()) {
        when (currentScreen) {
            is Screen.Add -> AddExpenseScreen(db.gastoDao())
            is Screen.Summary -> SummaryScreen(db.gastoDao(), db.presupuestoDao())
            is Screen.History -> HistoryScreen(db.gastoDao())
        }
    }
}

@Composable
fun MainBottomNavigation() {
    NavigationBar {
        NavigationBarItem(
            icon = { Icon(Screen.Add.icon, contentDescription = Screen.Add.title) },
            label = { Text(Screen.Add.title) },
            selected = currentScreen is Screen.Add,
            onClick = { currentScreen = Screen.Add }
        )
        NavigationBarItem(
            icon = { Icon(Screen.Summary.icon, contentDescription = Screen.Summary.title) },
            label = { Text(Screen.Summary.title) },
            selected = currentScreen is Screen.Summary,
            onClick = { currentScreen = Screen.Summary }
        )
        NavigationBarItem(
            icon = { Icon(Screen.History.icon, contentDescription = Screen.History.title) },
            label = { Text(Screen.History.title) },
            selected = currentScreen is Screen.History,
            onClick = { currentScreen = Screen.History }
        )
    }
}

// ----------------------
// HistoryScreen con scroll y edición
// ----------------------
@Composable
fun HistoryScreen(gastoDao: GastoDao) {
    var gastos by remember { mutableStateOf(listOf<Gasto>()) }
    val scope = rememberCoroutineScope()

    // Estado para edición
    var gastoEditar by remember { mutableStateOf<Gasto?>(null) }
    var showDialog by remember { mutableStateOf(false) }

    // Carga inicial
    LaunchedEffect(Unit) {
        gastos = gastoDao.getAll()
    }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Text("Historial de Gastos", style = MaterialTheme.typography.titleLarge)
        Spacer(modifier = Modifier.height(16.dp))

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
