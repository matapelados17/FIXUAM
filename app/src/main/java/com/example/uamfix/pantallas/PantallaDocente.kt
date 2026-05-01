package com.example.uamfix.pantallas

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.List
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.uamfix.model.Reporte
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PantallaDocente(alCerrarSesion: () -> Unit) {
    var pestanaActual by remember { mutableIntStateOf(0) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Portal Docente: $usuarioActualLogueado", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 18.sp) },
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
                    icon = { Icon(Icons.Filled.Add, contentDescription = "Generar") },
                    label = { Text("Generar") },
                    selected = pestanaActual == 0,
                    onClick = { pestanaActual = 0 },
                    colors = NavigationBarItemDefaults.colors(indicatorColor = colorFondoBase)
                )
                NavigationBarItem(
                    icon = { Icon(Icons.Filled.List, contentDescription = "Historial") },
                    label = { Text("Historial") },
                    selected = pestanaActual == 1,
                    onClick = { pestanaActual = 1 },
                    colors = NavigationBarItemDefaults.colors(indicatorColor = colorFondoBase)
                )
            }
        }
    ) { paddingValues ->
        Box(modifier = Modifier.padding(paddingValues).fillMaxSize().background(colorFondoBase)) {
            if (pestanaActual == 0) VistaGenerarReporte() else VistaHistorialDocente()
        }
    }
}

@Composable
fun VistaGenerarReporte() {
    val formatoFecha = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault())
    val horaActual = formatoFecha.format(Date())

    var edificio by remember { mutableStateOf("") }
    var aula by remember { mutableStateOf("") }
    var descripcion by remember { mutableStateOf("") }

    Column(modifier = Modifier.padding(16.dp).fillMaxSize()) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(4.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("Nuevo Reporte", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = colorPrincipal)
                Spacer(modifier = Modifier.height(16.dp))

                // Aquí usamos el usuario global
                OutlinedTextField(value = usuarioActualLogueado, onValueChange = {}, label = { Text("Docente") }, enabled = false, modifier = Modifier.fillMaxWidth())
                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(value = horaActual, onValueChange = {}, label = { Text("Fecha y Hora") }, enabled = false, modifier = Modifier.fillMaxWidth())
                Spacer(modifier = Modifier.height(8.dp))

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = edificio, onValueChange = { edificio = it }, label = { Text("Edificio") }, modifier = Modifier.weight(1f))
                    OutlinedTextField(value = aula, onValueChange = { aula = it }, label = { Text("Aula") }, modifier = Modifier.weight(1f))
                }
                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(value = descripcion, onValueChange = { descripcion = it }, label = { Text("Descripción del problema") }, modifier = Modifier.fillMaxWidth().height(100.dp), maxLines = 4)
                Spacer(modifier = Modifier.height(16.dp))

                Button(
                    onClick = {
                        if(edificio.isNotBlank() && aula.isNotBlank() && descripcion.isNotBlank()) {
                            val nuevoReporte = Reporte(
                                identificadorReporte = "RPT-00${reportesGlobales.size + 1}",
                                descripcionProblema = descripcion,
                                edificio = edificio,
                                aula = aula,
                                fechaHora = horaActual,
                                nombreDocente = usuarioActualLogueado // Se guarda con su nombre real
                            )
                            reportesGlobales.add(nuevoReporte)
                            edificio = ""
                            aula = ""
                            descripcion = ""
                        }
                    },
                    modifier = Modifier.fillMaxWidth().height(50.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = colorPrincipal)
                ) {
                    Text("Enviar Reporte", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
fun VistaHistorialDocente() {
    // Solo mostramos los reportes que coincidan con el usuario actual
    val reportesMios = reportesGlobales.filter { it.nombreDocente == usuarioActualLogueado }

    LazyColumn(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        if (reportesMios.isEmpty()) {
            item { Text("No has generado ningún reporte.", color = Color.Gray) }
        }
        items(reportesMios) { reporte ->
            CardReporte(reporte, tipoVista = 0, onAccion = {})
            Spacer(modifier = Modifier.height(8.dp))
        }
    }
}