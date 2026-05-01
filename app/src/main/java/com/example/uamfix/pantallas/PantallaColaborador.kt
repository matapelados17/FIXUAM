package com.example.uamfix.pantallas

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.uamfix.model.EstadoReporte
import com.example.uamfix.model.Reporte

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PantallaColaborador(alCerrarSesion: () -> Unit) {
    var pestanaActual by remember { mutableIntStateOf(0) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Soporte: $usuarioActualLogueado", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 18.sp) },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = colorPrincipal),
                actions = {
                    IconButton(onClick = alCerrarSesion) {
                        Icon(Icons.AutoMirrored.Filled.ExitToApp, contentDescription = "Cerrar Sesión", tint = Color.White)
                    }
                }
            )
        },
        bottomBar = {
            NavigationBar(containerColor = Color.White) {
                NavigationBarItem(
                    icon = { Icon(Icons.Filled.Warning, contentDescription = "Pendientes") },
                    label = { Text("Pendientes") },
                    selected = pestanaActual == 0,
                    onClick = { pestanaActual = 0 },
                    colors = NavigationBarItemDefaults.colors(indicatorColor = colorFondoBase)
                )
                NavigationBarItem(
                    icon = { Icon(Icons.Filled.Build, contentDescription = "Mis Tareas") },
                    label = { Text("Mis Tareas") },
                    selected = pestanaActual == 1,
                    onClick = { pestanaActual = 1 },
                    colors = NavigationBarItemDefaults.colors(indicatorColor = colorFondoBase)
                )
            }
        }
    ) { paddingValues ->
        Box(modifier = Modifier.padding(paddingValues).fillMaxSize().background(colorFondoBase)) {

            if (pestanaActual == 0) {
                val pendientes = reportesGlobales.filter { it.estadoActual == EstadoReporte.PENDIENTE }
                LazyColumn(modifier = Modifier.fillMaxSize().padding(16.dp)) {
                    if (pendientes.isEmpty()) item { Text("No hay reportes pendientes. ¡Todo en orden!", color = Color.Gray) }

                    items(pendientes) { reporte ->
                        CardReporte(reporte, tipoVista = 1) {
                            // Toma el reporte
                            val index = reportesGlobales.indexOf(reporte)
                            if (index != -1) {
                                reportesGlobales[index] = reporte.copy(
                                    estadoActual = EstadoReporte.EN_PROCESO,
                                    nombreColaboradorAsignado = usuarioActualLogueado
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                    }
                }
            } else {
                val misTareas = reportesGlobales.filter { it.nombreColaboradorAsignado == usuarioActualLogueado }
                LazyColumn(modifier = Modifier.fillMaxSize().padding(16.dp)) {
                    if (misTareas.isEmpty()) item { Text("No has tomado ningún reporte aún.", color = Color.Gray) }

                    items(misTareas) { reporte ->
                        CardReporte(reporte, tipoVista = 2) {
                            // Resuelve el reporte
                            val index = reportesGlobales.indexOf(reporte)
                            if (index != -1) {
                                reportesGlobales[index] = reporte.copy(estadoActual = EstadoReporte.SOLUCIONADO)
                            }
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                    }
                }
            }
        }
    }
}

// Tarjeta INTELIGENTE: tipoVista (0 = Docente, 1 = Colab Pendientes, 2 = Colab Mis Tareas)
@Composable
fun CardReporte(reporte: Reporte, tipoVista: Int, onAccion: () -> Unit) {
    // Definimos el color según el estado
    val colorEstado = when (reporte.estadoActual) {
        EstadoReporte.PENDIENTE -> Color.Red
        EstadoReporte.EN_PROCESO -> Color(0xFFE65100) // Naranja
        EstadoReporte.SOLUCIONADO -> Color(0xFF4CAF50) // Verde
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(reporte.identificadorReporte, fontWeight = FontWeight.Bold, color = colorPrincipal)
                Text(reporte.estadoActual.name.replace("_", " "), fontWeight = FontWeight.Bold, color = colorEstado, fontSize = 12.sp)
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text("Ubicación: ${reporte.edificio} - Aula ${reporte.aula}", fontWeight = FontWeight.Medium)
            Text("Docente: ${reporte.nombreDocente}", fontSize = 14.sp, color = Color.Gray)

            if (reporte.nombreColaboradorAsignado != null) {
                Text("Atendido por: ${reporte.nombreColaboradorAsignado}", fontSize = 14.sp, color = colorPrincipal)
            }

            Text("Fecha: ${reporte.fechaHora}", fontSize = 12.sp, color = Color.Gray)
            Spacer(modifier = Modifier.height(8.dp))
            Text(reporte.descripcionProblema, fontSize = 14.sp)

            // Botón de TOMAR (Si es Colaborador y está pendiente)
            if (tipoVista == 1 && reporte.estadoActual == EstadoReporte.PENDIENTE) {
                Spacer(modifier = Modifier.height(12.dp))
                Button(
                    onClick = onAccion,
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFE65100))
                ) {
                    Text("Tomar Reporte", fontWeight = FontWeight.Bold)
                }
            }

            // Botón de RESOLVER (Si es Colaborador, es su tarea, y está en proceso)
            if (tipoVista == 2 && reporte.estadoActual == EstadoReporte.EN_PROCESO) {
                Spacer(modifier = Modifier.height(12.dp))
                Button(
                    onClick = onAccion,
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF4CAF50))
                ) {
                    Text("Marcar como Solucionado", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}