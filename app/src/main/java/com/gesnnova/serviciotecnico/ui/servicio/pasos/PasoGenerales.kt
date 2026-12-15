package com.gesnnova.serviciotecnico.ui.servicio.pasos

import androidx.compose.animation.core.copy
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.Assignment
import androidx.compose.material.icons.filled.Business
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Place
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.gesnnova.serviciotecnico.data.local.ServicioEntity
import com.gesnnova.serviciotecnico.modelo.TipoServicio
import com.gesnnova.serviciotecnico.ui.componentes.CampoTexto
import com.gesnnova.serviciotecnico.ui.componentes.SelectorSegmentado
import com.gesnnova.serviciotecnico.ui.componentes.aLocalDateUtc
import com.gesnnova.serviciotecnico.ui.componentes.aMilisUtc
import com.gesnnova.serviciotecnico.ui.servicio.Actualizar
import java.time.LocalTime
import java.time.format.DateTimeFormatter

val formatoFecha = DateTimeFormatter.ofPattern("dd/MM/yyyy")

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PasoGenerales(servicio: ServicioEntity, onActualizar: Actualizar){

    val colorScheme = MaterialTheme.colorScheme
    var mostrarCalendario by rememberSaveable { mutableStateOf(false) }
    var mostrarReloj by rememberSaveable { mutableStateOf(false) }

    Column (
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ){
        // --- SECCIÓN: INFORMACIÓN DEL CASO ---
        SeccionCard(titulo = "Información del Caso", icono = Icons.Default.Assignment) {
            CampoTexto(
                valor = servicio.numeroCaso,
                onCambio = { nuevo -> onActualizar { it.copy(numeroCaso = nuevo) } },
                etiqueta = "N° de caso",
                mayusculas = KeyboardCapitalization.Characters,
                modifier = Modifier.fillMaxWidth()
            )

            Text(
                "Tipo de Servicio",
                style = MaterialTheme.typography.labelMedium,
                color = colorScheme.primary,
                fontWeight = FontWeight.Bold
            )

            SelectorSegmentado(
                opciones = TipoServicio.entries,
                seleccion = servicio.tipoServicio,
                texto = { if (it == TipoServicio.PREVENTIVO) "Preventivo" else "Correctivo" },
                onSeleccion = { tipo -> onActualizar { it.copy(tipoServicio = tipo) } }
            )
        }

        // --- SECCIÓN: DATOS DEL CLIENTE ---
        SeccionCard(titulo = "Datos del Cliente", icono = Icons.Default.Business) {
            CampoTexto(
                valor = servicio.empresa,
                onCambio = { nuevo -> onActualizar { it.copy(empresa = nuevo) } },
                etiqueta = "Empresa",
                mayusculas = KeyboardCapitalization.Words,
                modifier = Modifier.fillMaxWidth()
            )

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Box(modifier = Modifier.weight(1f)) {
                    CampoTexto(
                        valor = servicio.nit,
                        onCambio = { nuevo -> onActualizar { it.copy(nit = nuevo) } },
                        etiqueta = "NIT",
                        teclado = KeyboardType.Text,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                Box(modifier = Modifier.weight(1f)) {
                    CampoTexto(
                        valor = servicio.ciudad,
                        onCambio = { nuevo -> onActualizar { it.copy(ciudad = nuevo) } },
                        etiqueta = "Ciudad",
                        mayusculas = KeyboardCapitalization.Words,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            CampoTexto(
                valor = servicio.contacto,
                onCambio = { nuevo -> onActualizar { it.copy(contacto = nuevo) } },
                etiqueta = "Nombre de Contacto",
                mayusculas = KeyboardCapitalization.Words,
                modifier = Modifier.fillMaxWidth()
            )

            CampoTexto(
                valor = servicio.cedulaContacto,
                onCambio = { nuevo -> onActualizar { it.copy(cedulaContacto = nuevo) } },
                etiqueta = "Cédula de Contacto",
                teclado = KeyboardType.Number,
                modifier = Modifier.fillMaxWidth()
            )

            CampoTexto(
                valor = servicio.direccion,
                onCambio = { nuevo -> onActualizar { it.copy(direccion = nuevo) } },
                etiqueta = "Dirección",
                mayusculas = KeyboardCapitalization.Words,
                modifier = Modifier.fillMaxWidth()
            )
        }

        // --- SECCIÓN: TIEMPOS Y REGISTRO ---
        SeccionCard(titulo = "Tiempos", icono = Icons.Default.Schedule) {
            OutlinedTextField(
                value = servicio.fecha.format(formatoFecha),
                onValueChange = {},
                readOnly = true,
                label = { Text("Fecha del servicio") },
                trailingIcon = {
                    IconButton(onClick = { mostrarCalendario = true }) {
                        Icon(Icons.Default.DateRange, contentDescription = null, tint = colorScheme.primary)
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = colorScheme.primary,
                    unfocusedBorderColor = Color.LightGray.copy(alpha = 0.5f)
                )
            )

            val llegada = servicio.horaLlegada
            if (llegada == null) {
                Button(
                    onClick = { onActualizar { it.copy(horaLlegada = LocalTime.now().withSecond(0).withNano(0)) } },
                    modifier = Modifier.fillMaxWidth().height(48.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = colorScheme.primary)
                ) {
                    Icon(Icons.Default.Place, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Registrar Llegada", fontWeight = FontWeight.Bold)
                }
            } else {
                Surface(
                    color = colorScheme.primaryContainer.copy(alpha = 0.3f),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, colorScheme.primary.copy(alpha = 0.2f))
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp).fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.AccessTime, contentDescription = null, tint = colorScheme.primary, modifier = Modifier.size(20.dp))
                            Spacer(Modifier.width(12.dp))
                            Text(
                                text = "Llegada: %02d:%02d".format(llegada.hour, llegada.minute),
                                style = MaterialTheme.typography.bodyLarge,
                                fontWeight = FontWeight.Bold,
                                color = colorScheme.primary
                            )
                        }
                        IconButton(onClick = { mostrarReloj = true }) {
                            Icon(Icons.Default.Edit, contentDescription = "Editar", tint = colorScheme.primary, modifier = Modifier.size(20.dp))
                        }
                    }
                }
            }
        }
    }

    // --- DIÁLOGOS (Calendario y Reloj) ---
    if (mostrarCalendario) {
        val estadoFecha = rememberDatePickerState(initialSelectedDateMillis = servicio.fecha.aMilisUtc())
        DatePickerDialog(
            onDismissRequest = { mostrarCalendario = false },
            confirmButton = {
                TextButton(onClick = {
                    estadoFecha.selectedDateMillis?.let { millis -> onActualizar { it.copy(fecha = millis.aLocalDateUtc()) } }
                    mostrarCalendario = false
                }) { Text("Aceptar", color = colorScheme.primary, fontWeight = FontWeight.Bold) }
            },
            dismissButton = {
                TextButton(onClick = { mostrarCalendario = false }) { Text("Cancelar", color = Color.Gray) }
            }
        ) { DatePicker(state = estadoFecha) }
    }

    if (mostrarReloj) {
        val estadoHora = rememberTimePickerState(
            initialHour = servicio.horaLlegada?.hour ?: 8,
            initialMinute = servicio.horaLlegada?.minute ?: 0,
            is24Hour = true
        )
        AlertDialog(
            onDismissRequest = { mostrarReloj = false },
            confirmButton = {
                TextButton(onClick = {
                    onActualizar { it.copy(horaLlegada = LocalTime.of(estadoHora.hour, estadoHora.minute)) }
                    mostrarReloj = false
                }) { Text("Aceptar", color = colorScheme.primary, fontWeight = FontWeight.Bold) }
            },
            dismissButton = {
                TextButton(onClick = { mostrarReloj = false }) { Text("Cancelar", color = Color.Gray) }
            },
            text = { TimePicker(state = estadoHora) }
        )
    }
}

@Composable
fun SeccionCard(titulo: String, icono: ImageVector, contenido: @Composable ColumnScope.() -> Unit) {
    val colorScheme = MaterialTheme.colorScheme
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(start = 4.dp)) {
            Icon(icono, contentDescription = null, tint = colorScheme.primary, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(8.dp))
            Text(text = titulo, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = colorScheme.primary)
        }
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
            shape = RoundedCornerShape(16.dp),
            content = { Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp), content = contenido) }
        )
    }
}