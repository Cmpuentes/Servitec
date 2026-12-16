package com.gesnnova.serviciotecnico.ui.servicio.pasos

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Checklist
import androidx.compose.material.icons.filled.DoneAll
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.automirrored.filled.Notes
import androidx.compose.material.icons.filled.Security
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import com.gesnnova.serviciotecnico.data.local.ServicioEntity
import com.gesnnova.serviciotecnico.data.local.marcarChecklistCompleto
import com.gesnnova.serviciotecnico.modelo.TipoServicio
import com.gesnnova.serviciotecnico.pdf.ItemChecklist
import com.gesnnova.serviciotecnico.ui.componentes.CampoTexto
import com.gesnnova.serviciotecnico.ui.componentes.FilaChecklist
import com.gesnnova.serviciotecnico.ui.componentes.PreguntaSiNo
import com.gesnnova.serviciotecnico.ui.componentes.TarjetaSeccion
import com.gesnnova.serviciotecnico.ui.servicio.Actualizar

/**
 * Las 9 actividades con columna de fotos, en el orden del formato de inventario.
 * Cada una sabe leer su ítem del servicio y escribirlo de vuelta.
 */
private class Actividad(
    val nombre: String,
    val leer: (ServicioEntity) -> ItemChecklist,
    val escribir: (ServicioEntity, ItemChecklist) -> ServicioEntity
)

private val actividades = listOf(
    Actividad("Limpieza interna y externa", { it.limpiezaInternaExterna }, { s, i -> s.copy(limpiezaInternaExterna = i) }),
    Actividad("Aplicación de parches y revisión del S.O.", { it.parchesRevisionSo }, { s, i -> s.copy(parchesRevisionSo = i) }),
    Actividad("Desfragmentación del disco duro", { it.desfragmentacion }, { s, i -> s.copy(desfragmentacion = i) }),
    Actividad("Prueba rápida de componentes (UEFI)", { it.pruebaUefi }, { s, i -> s.copy(pruebaUefi = i) }),
    Actividad("Actualización y revisión de drivers", { it.actualizacionDrivers }, { s, i -> s.copy(actualizacionDrivers = i) }),
    Actividad("Eliminación de archivos temporales", { it.eliminacionTemporales }, { s, i -> s.copy(eliminacionTemporales = i) }),
    Actividad("Limpieza de ventiladores", { it.limpiezaVentiladores }, { s, i -> s.copy(limpiezaVentiladores = i) }),
    Actividad("Diagnóstico o asesoría en PC y accesorios", { it.diagnosticoAsesoria }, { s, i -> s.copy(diagnosticoAsesoria = i) }),
    Actividad("Revisión de programas de arranque", { it.revisionArranque }, { s, i -> s.copy(revisionArranque = i) })
)

@Composable
fun PasoTrabajo(servicio: ServicioEntity, onActualizar: Actualizar) {

    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {

        // ---------- Diagnóstico y trabajo ----------
        TarjetaSeccion(titulo = "Diagnóstico y trabajo", icono = Icons.Default.Description) {
            CampoTexto(
                valor = servicio.diagnostico,
                onCambio = { nuevo -> onActualizar { it.copy(diagnostico = nuevo) } },
                etiqueta = "Diagnóstico",
                mayusculas = KeyboardCapitalization.Sentences,
                unaLinea = false,
                minLineas = 2
            )
            CampoTexto(
                valor = servicio.trabajoRealizado,
                onCambio = { nuevo -> onActualizar { it.copy(trabajoRealizado = nuevo) } },
                etiqueta = "Trabajos realizados",
                mayusculas = KeyboardCapitalization.Sentences,
                unaLinea = false,
                minLineas = 5
            )
        }

        // ---------- Observaciones ----------
        TarjetaSeccion(titulo = "Observaciones", icono = Icons.AutoMirrored.Filled.Notes) {
            CampoTexto(
                valor = servicio.observaciones,
                onCambio = { nuevo -> onActualizar { it.copy(observaciones = nuevo) } },
                etiqueta = "Observaciones",
                mayusculas = KeyboardCapitalization.Sentences,
                unaLinea = false,
                minLineas = 3
            )

            // El switch no tiene estado propio: está activo si hay observaciones de inventario.
            val distintas = servicio.observacionesInventario != null
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "Usar observaciones distintas en el inventario",
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.weight(1f)
                )
                Switch(
                    checked = distintas,
                    onCheckedChange = { activo ->
                        onActualizar {
                            // Al activar, arranca con una copia de las observaciones actuales.
                            it.copy(observacionesInventario = if (activo) it.observaciones else null)
                        }
                    }
                )
            }

            val obsInventario = servicio.observacionesInventario
            if (obsInventario != null) {
                CampoTexto(
                    valor = obsInventario,
                    onCambio = { nuevo -> onActualizar { it.copy(observacionesInventario = nuevo) } },
                    etiqueta = "Observaciones del inventario",
                    mayusculas = KeyboardCapitalization.Sentences,
                    unaLinea = false,
                    minLineas = 3
                )
            }
        }

        // ---------- Antivirus ----------
        TarjetaSeccion(titulo = "Antivirus", icono = Icons.Default.Security) {
            CampoTexto(
                valor = servicio.antivirus,
                onCambio = { nuevo -> onActualizar { it.copy(antivirus = nuevo) } },
                etiqueta = "Antivirus instalado",
                mayusculas = KeyboardCapitalization.Words
            )
            PreguntaSiNo(
                pregunta = "¿Es el antivirus corporativo?",
                valor = servicio.antivirusCorporativo,
                onCambio = { valor -> onActualizar { it.copy(antivirusCorporativo = valor) } }
            )
            PreguntaSiNo(
                pregunta = "¿Tiene otro antivirus?",
                valor = servicio.antivirusOtro,
                onCambio = { valor -> onActualizar { it.copy(antivirusOtro = valor) } }
            )
            // El nombre del otro antivirus solo aparece si respondió que sí.
            if (servicio.antivirusOtro == true) {
                CampoTexto(
                    valor = servicio.antivirusOtroNombre,
                    onCambio = { nuevo -> onActualizar { it.copy(antivirusOtroNombre = nuevo) } },
                    etiqueta = "Nombre del otro antivirus",
                    mayusculas = KeyboardCapitalization.Words
                )
            }
            PreguntaSiNo(
                pregunta = "Limpieza de virus",
                valor = servicio.limpiezaVirus,
                onCambio = { valor -> onActualizar { it.copy(limpiezaVirus = valor) } }
            )
        }

        // ---------- Actividades ----------
        TarjetaSeccion(
            titulo = "Actividades",
            icono = Icons.Default.Checklist,
            descripcion = when (servicio.tipoServicio) {
                TipoServicio.PREVENTIVO -> "En preventivo se realizan todas las actividades. Marca la columna Foto según las evidencias que tomaste."
                TipoServicio.CORRECTIVO -> "Marca solo las actividades que realizaste. Las demás quedan en blanco."
                null -> "Elige el tipo de servicio en Datos generales."
            }
        ) {
            if (servicio.tipoServicio == TipoServicio.PREVENTIVO) {
                FilledTonalButton(
                    onClick = { onActualizar { it.marcarChecklistCompleto() } },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Default.DoneAll, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("Marcar todas como realizadas")
                }
            }

            actividades.forEachIndexed { indice, actividad ->
                if (indice > 0) HorizontalDivider()
                FilaChecklist(
                    actividad = actividad.nombre,
                    item = actividad.leer(servicio),
                    onCambio = { nuevo -> onActualizar { actividad.escribir(it, nuevo) } }
                )
            }
        }
    }
}
