package com.gesnnova.serviciotecnico.ui.servicio.pasos

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AssignmentTurnedIn
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.filled.Gavel
import androidx.compose.material.icons.filled.Inventory
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.gesnnova.serviciotecnico.data.local.ServicioEntity
import com.gesnnova.serviciotecnico.modelo.EstadoEquipo
import com.gesnnova.serviciotecnico.modelo.TipoFirma
import com.gesnnova.serviciotecnico.pdf.TiemposServicio
import com.gesnnova.serviciotecnico.ui.componentes.DialogoHora
import com.gesnnova.serviciotecnico.ui.componentes.PreguntaSiNo
import com.gesnnova.serviciotecnico.ui.componentes.SelectorSegmentado
import com.gesnnova.serviciotecnico.ui.componentes.TarjetaSeccion
import com.gesnnova.serviciotecnico.ui.servicio.AccionesFirma
import com.gesnnova.serviciotecnico.ui.servicio.Actualizar
import java.time.LocalTime

@Composable
fun PasoCierre(servicio: ServicioEntity, onActualizar: Actualizar, firmas: AccionesFirma) {

    var mostrarReloj by rememberSaveable { mutableStateOf(false) }

    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {

        // ---------- Condiciones generales (formato 1) ----------
        TarjetaSeccion(titulo = "Condiciones generales", icono = Icons.Default.Gavel) {
            PreguntaSiNo(
                pregunta = "¿Requiere equipo en préstamo?",
                valor = servicio.equipoPrestamo,
                onCambio = { valor -> onActualizar { it.copy(equipoPrestamo = valor) } }
            )
            SeccionFirmaCliente("Firma del cliente (préstamo)", TipoFirma.PRESTAMO, firmas)

            PreguntaSiNo(
                pregunta = "¿Confirma que el equipo queda funcional?",
                valor = servicio.confirmaFuncionalidad,
                onCambio = { valor -> onActualizar { it.copy(confirmaFuncionalidad = valor) } }
            )
        }

        // ---------- Calificación del servicio ----------
        TarjetaSeccion(
            titulo = "Calificación del servicio",
            icono = Icons.Default.Star,
            descripcion = "El cliente califica de 1 a 5, donde 5 es la más alta."
        ) {
            PreguntaCalificacion(
                pregunta = "Satisfacción global del servicio",
                valor = servicio.satisfaccionGlobal,
                onCambio = { valor -> onActualizar { it.copy(satisfaccionGlobal = valor) } }
            )
            PreguntaCalificacion(
                pregunta = "Atención del técnico en sitio",
                valor = servicio.atencionTecnico,
                onCambio = { valor -> onActualizar { it.copy(atencionTecnico = valor) } }
            )
            PreguntaCalificacion(
                pregunta = "Su problema fue solucionado",
                valor = servicio.problemaSolucionado,
                onCambio = { valor -> onActualizar { it.copy(problemaSolucionado = valor) } }
            )
            PreguntaCalificacion(
                pregunta = "Tiempo de respuesta a su solicitud",
                valor = servicio.tiempoRespuesta,
                onCambio = { valor -> onActualizar { it.copy(tiempoRespuesta = valor) } }
            )
        }

        // ---------- Aceptación del cliente (formato 1) ----------
        TarjetaSeccion(titulo = "Aceptación del cliente", icono = Icons.Default.AssignmentTurnedIn) {
            SeccionFirmaCliente("Firma de aceptación del cliente", TipoFirma.ACEPTACION, firmas)
        }

        // ---------- Inventario (formato 2) ----------
        TarjetaSeccion(titulo = "Inventario", icono = Icons.Default.Inventory) {
            Text("Estado del equipo", style = MaterialTheme.typography.bodyMedium)
            SelectorSegmentado(
                opciones = EstadoEquipo.entries,
                seleccion = servicio.estadoEquipo,
                texto = { if (it == EstadoEquipo.OPERABLE) "Operable" else "No operable" },
                onSeleccion = { estado -> onActualizar { it.copy(estadoEquipo = estado) } }
            )
            SeccionFirmaCliente("Firma del cliente (inventario)", TipoFirma.INVENTARIO, firmas)
        }

        // ---------- Salida ----------
        TarjetaSeccion(titulo = "Salida", icono = Icons.Default.Schedule) {
            val salida = servicio.horaSalida
            if (salida == null) {
                Button(
                    onClick = {
                        onActualizar { it.copy(horaSalida = LocalTime.now().withSecond(0).withNano(0)) }
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.AutoMirrored.Filled.ExitToApp, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("Registrar salida")
                }
            } else {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "Salida: %02d:%02d".format(salida.hour, salida.minute),
                        style = MaterialTheme.typography.bodyLarge,
                        modifier = Modifier.weight(1f)
                    )
                    IconButton(onClick = { mostrarReloj = true }) {
                        Icon(Icons.Default.Edit, contentDescription = "Editar hora de salida")
                    }
                }
            }

            // El mismo cálculo que imprime el PDF
            val intervencion = TiemposServicio(servicio.fecha, servicio.horaLlegada, servicio.horaSalida)
                .tiempoIntervencion
            Text(
                text = when {
                    servicio.horaLlegada == null -> "Registra la llegada en Datos generales para calcular el tiempo."
                    intervencion == null -> "El tiempo de intervención se calcula al registrar la salida."
                    else -> "Tiempo de intervención: $intervencion"
                },
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }

    if (mostrarReloj) {
        DialogoHora(
            horaInicial = servicio.horaSalida,
            onAceptar = { hora -> onActualizar { it.copy(horaSalida = hora) } },
            onCerrar = { mostrarReloj = false }
        )
    }
}

/** Una pregunta con su calificación de 1 a 5. Reutiliza el selector genérico con números. */
@Composable
private fun PreguntaCalificacion(
    pregunta: String,
    valor: Int?,
    onCambio: (Int) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(pregunta, style = MaterialTheme.typography.bodyMedium)
        SelectorSegmentado(
            opciones = (1..5).toList(),
            seleccion = valor,
            texto = { it.toString() },
            onSeleccion = onCambio
        )
    }
}
