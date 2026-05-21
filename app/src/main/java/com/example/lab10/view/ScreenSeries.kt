package com.example.lab10.view

import android.util.Log
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import com.example.lab10.data.SerieApiService
import com.example.lab10.data.SerieModel
import kotlinx.coroutines.launch

@Composable
fun ContenidoSeriesListado(navController: NavHostController, servicio: SerieApiService) {
    val listaSeries = remember { mutableStateListOf<SerieModel>() }
    var isLoading by remember { mutableStateOf(true) }
    var errorOccurred by remember { mutableStateOf(false) }
    val coroutineScope = rememberCoroutineScope()

    fun loadSeries() {
        coroutineScope.launch {
            isLoading = true
            errorOccurred = false
            try {
                val listado = servicio.selectSeries()
                listaSeries.clear()
                listaSeries.addAll(listado)
            } catch (e: Exception) {
                Log.e("LIST_SERIES", "Error fetching series", e)
                errorOccurred = true
            } finally {
                isLoading = false
            }
        }
    }

    LaunchedEffect(Unit) {
        loadSeries()
    }

    Column(modifier = Modifier.fillMaxSize()) {
        if (isLoading) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
        } else if (errorOccurred) {
            Box(modifier = Modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        imageVector = Icons.Default.Warning,
                        contentDescription = "Error",
                        tint = MaterialTheme.colorScheme.error,
                        modifier = Modifier.size(56.dp)
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = "No se pudo conectar al servidor Django",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Verifica que el servidor de Django esté corriendo y que settings.py esté configurado de forma correcta.",
                        fontSize = 14.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )
                    Spacer(modifier = Modifier.height(24.dp))
                    Button(onClick = { loadSeries() }) {
                        Text("Reintentar")
                    }
                }
            }
        } else if (listaSeries.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "No hay series registradas",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(text = "Haz clic en el botón '+' para agregar una nueva.")
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(bottom = 80.dp)
            ) {
                item {
                    Text(
                        text = "Mis Series de TV",
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(start = 16.dp, top = 20.dp, bottom = 12.dp)
                    )
                }

                items(listaSeries) { item ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 6.dp),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surface
                        ),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Surface(
                                        color = MaterialTheme.colorScheme.secondaryContainer,
                                        shape = RoundedCornerShape(6.dp)
                                    ) {
                                        Text(
                                            text = "#${item.id}",
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = item.name,
                                        fontSize = 18.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                                Spacer(modifier = Modifier.height(6.dp))
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    CategoryBadge(item.category)
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Text(
                                        text = item.release_date,
                                        fontSize = 13.sp,
                                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                                    )
                                }
                                Spacer(modifier = Modifier.height(8.dp))
                                RatingStars(item.rating)
                            }

                            Row(
                                horizontalArrangement = Arrangement.End,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                IconButton(
                                    onClick = {
                                        navController.navigate("serieVer/${item.id}")
                                        Log.e("SERIE-VER", "ID = ${item.id}")
                                    }
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.Edit,
                                        contentDescription = "Editar",
                                        tint = MaterialTheme.colorScheme.primary
                                    )
                                }
                                IconButton(
                                    onClick = {
                                        navController.navigate("serieDel/${item.id}")
                                        Log.e("SERIE-DEL", "ID = ${item.id}")
                                    }
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.Delete,
                                        contentDescription = "Eliminar",
                                        tint = MaterialTheme.colorScheme.error
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun RatingStars(rating: Int) {
    Row {
        repeat(5) { index ->
            val isFilled = index < rating
            Icon(
                imageVector = Icons.Filled.Star,
                contentDescription = "Star",
                tint = if (isFilled) Color(0xFFFFB300) else Color.LightGray,
                modifier = Modifier.size(16.dp)
            )
        }
    }
}

@Composable
fun CategoryBadge(category: String) {
    val backgroundColor = when (category.lowercase()) {
        "comedia", "comedy" -> Color(0xFFE8F5E9)
        "drama" -> Color(0xFFE3F2FD)
        "accion", "acción", "action" -> Color(0xFFFBE9E7)
        "terror", "horror" -> Color(0xFFECEFF1)
        "ciencia ficcion", "sci-fi" -> Color(0xFFF3E5F5)
        else -> Color(0xFFF5F5F5)
    }
    val textColor = when (category.lowercase()) {
        "comedia", "comedy" -> Color(0xFF2E7D32)
        "drama" -> Color(0xFF1565C0)
        "accion", "acción", "action" -> Color(0xFFD84315)
        "terror", "horror" -> Color(0xFF37474F)
        "ciencia ficcion", "sci-fi" -> Color(0xFF6A1B9A)
        else -> Color(0xFF616161)
    }

    Surface(
        color = backgroundColor,
        shape = RoundedCornerShape(8.dp),
        modifier = Modifier.padding(vertical = 4.dp)
    ) {
        Text(
            text = category,
            color = textColor,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
        )
    }
}

@Composable
fun ContenidoSerieEditar(navController: NavHostController, servicio: SerieApiService, pid: Int = 0) {
    var id by remember { mutableStateOf(pid) }
    var name by remember { mutableStateOf("") }
    var release_date by remember { mutableStateOf("") }
    var rating by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("") }

    var isLoading by remember { mutableStateOf(false) }
    var isSaving by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    val coroutineScope = rememberCoroutineScope()

    if (pid != 0) {
        LaunchedEffect(pid) {
            isLoading = true
            try {
                val response = servicio.selectSerie(pid.toString())
                if (response.isSuccessful) {
                    val body = response.body()
                    if (body != null) {
                        name = body.name
                        release_date = body.release_date
                        rating = body.rating.toString()
                        category = body.category
                    }
                } else {
                    errorMessage = "Error al obtener los datos de la serie (${response.code()})"
                }
            } catch (e: Exception) {
                Log.e("EDIT_SERIE", "Error loading serie", e)
                errorMessage = "Error de conexión con el servidor"
            } finally {
                isLoading = false
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = if (pid == 0) "Crear Nueva Serie" else "Editar Serie",
            fontSize = 24.sp,
            fontWeight = FontWeight.ExtraBold,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.padding(bottom = 24.dp)
        )

        if (isLoading) {
            Box(modifier = Modifier.fillMaxWidth().height(200.dp), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
        } else {
            OutlinedTextField(
                value = if (pid == 0) "Auto-generado" else pid.toString(),
                onValueChange = {},
                label = { Text("ID (Solo lectura)") },
                readOnly = true,
                enabled = false,
                modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp),
                shape = RoundedCornerShape(12.dp)
            )

            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text("Nombre de la Serie") },
                placeholder = { Text("Ej. Stranger Things") },
                modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp),
                shape = RoundedCornerShape(12.dp),
                singleLine = true
            )

            OutlinedTextField(
                value = release_date,
                onValueChange = { release_date = it },
                label = { Text("Fecha de Lanzamiento") },
                placeholder = { Text("Ej. 2016-07-15") },
                modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp),
                shape = RoundedCornerShape(12.dp),
                singleLine = true
            )

            OutlinedTextField(
                value = rating,
                onValueChange = { rating = it },
                label = { Text("Valoración (1 al 5)") },
                placeholder = { Text("Ej. 5") },
                modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp),
                shape = RoundedCornerShape(12.dp),
                singleLine = true
            )

            OutlinedTextField(
                value = category,
                onValueChange = { category = it },
                label = { Text("Categoría / Género") },
                placeholder = { Text("Ej. Ciencia Ficción") },
                modifier = Modifier.fillMaxWidth().padding(bottom = 24.dp),
                shape = RoundedCornerShape(12.dp),
                singleLine = true
            )

            errorMessage?.let {
                Text(
                    text = it,
                    color = MaterialTheme.colorScheme.error,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(bottom = 16.dp)
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                OutlinedButton(
                    onClick = { navController.popBackStack() },
                    modifier = Modifier.weight(1f).height(50.dp),
                    shape = RoundedCornerShape(12.dp),
                    enabled = !isSaving
                ) {
                    Text("Cancelar")
                }

                Button(
                    onClick = {
                        if (name.isBlank() || release_date.isBlank() || rating.isBlank() || category.isBlank()) {
                            errorMessage = "Todos los campos son obligatorios"
                            return@Button
                        }
                        val ratingVal = rating.toIntOrNull()
                        if (ratingVal == null || ratingVal !in 1..5) {
                            errorMessage = "La valoración debe ser un número entero entre 1 y 5"
                            return@Button
                        }

                        coroutineScope.launch {
                            isSaving = true
                            errorMessage = null
                            val objSerie = SerieModel(
                                id = pid,
                                name = name.trim(),
                                release_date = release_date.trim(),
                                rating = ratingVal,
                                category = category.trim()
                            )

                            try {
                                val response = if (pid == 0) {
                                    servicio.insertSerie(objSerie)
                                } else {
                                    servicio.updateSerie(pid.toString(), objSerie)
                                }

                                if (response.isSuccessful) {
                                    navController.navigate("series") {
                                        popUpTo("series") { inclusive = true }
                                    }
                                } else {
                                    errorMessage = "Error del servidor al guardar (${response.code()})"
                                }
                            } catch (e: Exception) {
                                Log.e("SAVE_SERIE", "Error saving", e)
                                errorMessage = "Error de conexión al intentar guardar"
                            } finally {
                                isSaving = false
                            }
                        }
                    },
                    modifier = Modifier.weight(1f).height(50.dp),
                    shape = RoundedCornerShape(12.dp),
                    enabled = !isSaving
                ) {
                    if (isSaving) {
                        CircularProgressIndicator(
                            color = Color.White,
                            modifier = Modifier.size(24.dp),
                            strokeWidth = 2.dp
                        )
                    } else {
                        Text("Grabar")
                    }
                }
            }
        }
    }
}

@Composable
fun ContenidoSerieEliminar(navController: NavHostController, servicio: SerieApiService, id: Int) {
    val coroutineScope = rememberCoroutineScope()
    var showDialog by remember { mutableStateOf(true) }
    var isDeleting by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    if (showDialog) {
        AlertDialog(
            onDismissRequest = {
                showDialog = false
                navController.popBackStack()
            },
            icon = {
                Icon(
                    imageVector = Icons.Default.Warning,
                    contentDescription = "Alerta",
                    tint = MaterialTheme.colorScheme.error,
                    modifier = Modifier.size(40.dp)
                )
            },
            title = {
                Text(
                    text = "Confirmar Eliminación",
                    fontWeight = FontWeight.Bold,
                    fontSize = 20.sp
                )
            },
            text = {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("¿Está seguro de que desea eliminar permanentemente la serie con ID $id?")
                    errorMessage?.let {
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = it,
                            color = MaterialTheme.colorScheme.error,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            },
            confirmButton = {
                Button(
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.error
                    ),
                    enabled = !isDeleting,
                    onClick = {
                        coroutineScope.launch {
                            isDeleting = true
                            errorMessage = null
                            try {
                                val response = servicio.deleteSerie(id.toString())
                                if (response.isSuccessful) {
                                    showDialog = false
                                    navController.navigate("series") {
                                        popUpTo("series") { inclusive = true }
                                    }
                                } else {
                                    errorMessage = "Error del servidor al eliminar (${response.code()})"
                                }
                            } catch (e: Exception) {
                                Log.e("DEL_SERIE", "Error deleting", e)
                                errorMessage = "Error de conexión"
                            } finally {
                                isDeleting = false
                            }
                        }
                    }
                ) {
                    if (isDeleting) {
                        CircularProgressIndicator(
                            color = Color.White,
                            modifier = Modifier.size(18.dp),
                            strokeWidth = 2.dp
                        )
                    } else {
                        Text("Eliminar")
                    }
                }
            },
            dismissButton = {
                OutlinedButton(
                    enabled = !isDeleting,
                    onClick = {
                        showDialog = false
                        navController.popBackStack()
                    }
                ) {
                    Text("Cancelar")
                }
            }
        )
    }
}


