package com.gesnnova.serviciotecnico.ui.servicio

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.gesnnova.serviciotecnico.abrirPdf
import com.gesnnova.serviciotecnico.ui.servicio.pasos.PasoCierre
import com.gesnnova.serviciotecnico.ui.servicio.pasos.PasoEquipo
import com.gesnnova.serviciotecnico.ui.servicio.pasos.PasoGenerales
import com.gesnnova.serviciotecnico.ui.servicio.pasos.PasoPrevisita
import com.gesnnova.serviciotecnico.ui.servicio.pasos.PasoTrabajo

@Composable
fun PantallaServicio(
    onVolver: () -> Unit,
    viewModel: ServicioViewModel = hiltViewModel()
) {

    val estado by viewModel.estado.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val snackbar = remember { SnackbarHostState() }

    // Cuando el PDF está listo, se abre una sola vez y se avisa al ViewModel
    LaunchedEffect(estado.pdfListo) {
        estado.pdfListo?.let { archivo ->
            abrirPdf(context, archivo)
            viewModel.pdfAbierto()
        }
    }

    // Los mensajes (por ejemplo, un error) se muestran una sola vez en un Snackbar
    LaunchedEffect(estado.mensaje) {
        estado.mensaje?.let { texto ->
            snackbar.showSnackbar(texto)
            viewModel.mensajeMostrado()
        }
    }

    ContenidoServicio(
        estado = estado,
        snackbar = snackbar,
        onActualizar = viewModel::actualizar,
        onIrAPaso = viewModel::irAPaso,
        onSiguiente = viewModel::siguientePaso,
        onAnterior = viewModel::anteriorPaso,
        onGenerarPdf = viewModel::generarPdf,
        firmas = AccionesFirma(
            firmas = estado.firmas,
            onFirmar = viewModel::guardarFirma,
            onFirmante = viewModel::actualizarFirmante,
            onBorrar = viewModel::borrarFirma
        ),
        onVolver = onVolver
    )

}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ContenidoServicio(
    estado: ServicioUiState,
    snackbar: SnackbarHostState,
    onActualizar: Actualizar,
    onIrAPaso: (PasoServicio) -> Unit,
    onSiguiente: () -> Unit,
    onAnterior: () -> Unit,
    onGenerarPdf: () -> Unit,
    firmas: AccionesFirma,
    onVolver: () -> Unit
) {
    val servicio = estado.servicio
    val colorScheme = MaterialTheme.colorScheme

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = servicio?.numeroCaso?.ifBlank { null } ?: "Nuevo servicio",
                        fontWeight = FontWeight.Bold
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onVolver) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Volver"
                        )
                    }
                },
                actions = {
                    if (servicio != null) {
                        if (estado.generandoPdf) {
                            CircularProgressIndicator(
                                modifier = Modifier
                                    .padding(horizontal = 12.dp)
                                    .size(24.dp),
                                strokeWidth = 2.dp,
                                color = colorScheme.primary
                            )
                        } else {
                            IconButton(onClick = onGenerarPdf) {
                                Icon(Icons.Default.PictureAsPdf, contentDescription = "Generar PDF")
                            }
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = colorScheme.surface,
                    titleContentColor = colorScheme.primary,
                    navigationIconContentColor = colorScheme.primary,
                    actionIconContentColor = colorScheme.primary
                )
            )
        },
        snackbarHost = { SnackbarHost(snackbar) },
        bottomBar = {
            if (servicio != null) {
                // Usamos un Surface para elevar la barra inferior y separarla del contenido
                Surface(
                    tonalElevation = 3.dp,
                    shadowElevation = 8.dp,
                    color = colorScheme.surface
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .navigationBarsPadding()
                            .imePadding()
                            .padding(horizontal = 20.dp, vertical = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        OutlinedButton(
                            onClick = onAnterior,
                            enabled = estado.pasoActual.ordinal > 0,
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp),
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, colorScheme.primary)
                        ) {
                            Text("Anterior", fontWeight = FontWeight.Bold)
                        }

                        Button(
                            onClick = onSiguiente,
                            enabled = estado.pasoActual != PasoServicio.entries.last(),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = colorScheme.primary)
                        ) {
                            Text("Siguiente", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        },
        containerColor = colorScheme.background
    ) { padding ->
        Box(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
        ) {
            when {
                estado.cargando -> {
                    CircularProgressIndicator(
                        modifier = Modifier.align(Alignment.Center),
                        color = colorScheme.primary
                    )
                }

                servicio == null -> {
                    Column(
                        modifier = Modifier.align(Alignment.Center),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(Icons.Default.ErrorOutline, contentDescription = null, tint = Color.Gray, modifier = Modifier.size(48.dp))
                        Spacer(Modifier.height(8.dp))
                        Text("Servicio no encontrado", color = Color.Gray)
                    }
                }

                else -> {
                    Column(modifier = Modifier.fillMaxSize()) {
                        // Estilización de las pestañas
                        ScrollableTabRow(
                            selectedTabIndex = estado.pasoActual.ordinal,
                            containerColor = colorScheme.surface,
                            contentColor = colorScheme.primary,
                            edgePadding = 16.dp,
                            divider = {}, // Quitamos la línea divisoria por defecto para un look más limpio
                            indicator = { tabPositions ->
                                TabRowDefaults.SecondaryIndicator(
                                    modifier = Modifier.tabIndicatorOffset(tabPositions[estado.pasoActual.ordinal]),
                                    color = colorScheme.primary
                                )
                            }
                        ) {
                            PasoServicio.entries.forEach { paso ->
                                Tab(
                                    selected = paso == estado.pasoActual,
                                    onClick = { onIrAPaso(paso) },
                                    text = {
                                        Text(
                                            text = paso.titulo,
                                            fontSize = 13.sp,
                                            fontWeight = if (paso == estado.pasoActual) FontWeight.Bold else FontWeight.Normal
                                        )
                                    },
                                    selectedContentColor = colorScheme.primary,
                                    unselectedContentColor = Color.Gray
                                )
                            }
                        }

                        // Contenedor del paso actual
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .verticalScroll(rememberScrollState())
                                .padding(20.dp)
                        ) {
                            // Aquí se renderizan los pasos (PasoGenerales, PasoEquipo, etc.)
                            // Se recomienda que dentro de estos componentes uses Cards para agrupar campos
                            when (estado.pasoActual) {
                                PasoServicio.GENERALES -> PasoGenerales(servicio, onActualizar)
                                PasoServicio.EQUIPO -> PasoEquipo(servicio, onActualizar)
                                PasoServicio.PREVISITA -> PasoPrevisita(servicio, onActualizar, firmas)
                                PasoServicio.TRABAJO -> PasoTrabajo(servicio, onActualizar)
                                PasoServicio.CIERRE -> PasoCierre(servicio, onActualizar, firmas)
                            }

                            // Espacio extra al final para que el contenido no quede pegado a la barra inferior
                            Spacer(modifier = Modifier.height(24.dp))
                        }
                    }
                }
            }
        }
    }
}