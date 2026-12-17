package com.gesnnova.serviciotecnico.ui.historial

import com.gesnnova.serviciotecnico.data.local.ServicioEntity
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle

@Composable
fun PantallaHistorial(
    onAbrirAjustes: () -> Unit,
    onAbrirServicio: (Long) -> Unit,
    onAbrirCalibracion: () -> Unit,
    viewModel: HistorialViewModel = hiltViewModel()
){
    val estado by viewModel.estado.collectAsStateWithLifecycle()

    ContenidoHistorial(
        estado = estado,
        onNuevoServicio = {viewModel.crearServicio(onCreado = onAbrirServicio)},
        onAbrirServicio = onAbrirServicio,
        onAbrirAjustes = onAbrirAjustes,
        onAbrirCalibracion = onAbrirCalibracion,
        onEliminarServicio = viewModel::eliminarServicio
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ContenidoHistorial(
    estado: HistorialUiState,
    onNuevoServicio: () -> Unit,
    onAbrirServicio: (Long) -> Unit,
    onAbrirAjustes: () -> Unit,
    onAbrirCalibracion: () -> Unit,
    onEliminarServicio: (ServicioEntity) -> Unit = {}
){
    val colorScheme = MaterialTheme.colorScheme

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Servitec", fontWeight = FontWeight.Bold) },
                actions = {
                    IconButton(onClick = onAbrirCalibracion) {
                        Icon(Icons.Default.Build, contentDescription = "Calibración")
                    }
                    IconButton(onClick = onAbrirAjustes) {
                        Icon(Icons.Default.Settings, contentDescription = "Ajustes")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = colorScheme.surface,
                    titleContentColor = colorScheme.primary,
                    actionIconContentColor = colorScheme.primary
                )
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = onNuevoServicio,
                containerColor = colorScheme.primary,
                contentColor = colorScheme.onPrimary,
                icon = { Icon(Icons.Default.Add, contentDescription = null) },
                text = { Text("Nuevo servicio") }
            )
        },
        containerColor = colorScheme.background
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            when {
                estado.cargando -> {
                    CircularProgressIndicator(
                        modifier = Modifier.align(Alignment.Center),
                        color = colorScheme.primary
                    )
                }

                estado.servicios.isEmpty() -> {
                    Text(
                        text = "Aún no hay servicios.\nToca Nuevo servicio para empezar",
                        modifier = Modifier
                            .align(Alignment.Center)
                            .padding(32.dp),
                        color = Color.Gray,
                        fontSize = 16.sp,
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center
                    )
                }

                else -> {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(
                            start = 16.dp,
                            top = 16.dp,
                            end = 16.dp,
                            bottom = 88.dp // Espacio extra para que el FAB no tape la última tarjeta
                        ),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(estado.servicios, key = { it.id }) { servicio ->
                            TarjetaServicio(
                                servicio = servicio,
                                onClick = { onAbrirServicio(servicio.id) },
                                onEliminar = { onEliminarServicio(servicio) }
                            )
                        }
                    }
                }
            }
        }
    }
}