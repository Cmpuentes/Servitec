package com.gesnnova.serviciotecnico.ui.servicio.pasos

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Devices
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import com.gesnnova.serviciotecnico.data.local.ServicioEntity
import com.gesnnova.serviciotecnico.modelo.TipoEquipo
import com.gesnnova.serviciotecnico.ui.componentes.CampoTexto
import com.gesnnova.serviciotecnico.ui.componentes.SelectorSegmentado
import com.gesnnova.serviciotecnico.ui.componentes.TarjetaSeccion
import com.gesnnova.serviciotecnico.ui.servicio.Actualizar

@Composable
fun PasoEquipo(servicio: ServicioEntity, onActualizar: Actualizar) {

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {

        TarjetaSeccion(
            titulo = "Equipo",
            icono = Icons.Default.Devices,
        ) {
            Text(
                "Tipo de Dispositivo",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold
            )
            SelectorSegmentado(
                opciones = TipoEquipo.entries,
                seleccion = servicio.tipoEquipo,
                texto = { if (it == TipoEquipo.PORTATIL) "Portátil" else "PC" },
                onSeleccion = { tipo -> onActualizar { it.copy(tipoEquipo = tipo) } },
                modifier = Modifier.fillMaxWidth()
            )
            CampoTexto(
                valor = servicio.serial,
                onCambio = { nuevo -> onActualizar { it.copy(serial = nuevo) } },
                etiqueta = "Serial",
                mayusculas = KeyboardCapitalization.Characters,
                modifier = Modifier.fillMaxWidth()
            )

            Row (
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ){
                CampoTexto(
                    valor = servicio.marca,
                    onCambio = { nuevo -> onActualizar { it.copy(marca = nuevo) } },
                    etiqueta = "Marca",
                    mayusculas = KeyboardCapitalization.Words,
                    modifier = Modifier.weight(1f)
                )

                CampoTexto(
                    valor = servicio.modelo,
                    onCambio = { nuevo -> onActualizar { it.copy(modelo = nuevo) } },
                    etiqueta = "Modelo",
                    modifier = Modifier.weight(1f)
                )

            }

        }

        TarjetaSeccion(
            titulo = "Componentes",
            icono = Icons.Default.Memory,
            descripcion = "Llena solo los que apliquen al servicio"
        ) {
            CampoTexto(
                valor = servicio.procesador,
                onCambio = { nuevo -> onActualizar { it.copy(procesador = nuevo) } },
                etiqueta = "Procesador",
                modifier = Modifier.fillMaxWidth()
            )
            CampoTexto(
                valor = servicio.memoriaRam,
                onCambio = { nuevo -> onActualizar { it.copy(memoriaRam = nuevo) } },
                etiqueta = "Memoria RAM",
                modifier = Modifier.fillMaxWidth()
            )
            CampoTexto(
                valor = servicio.discoDuro,
                onCambio = { nuevo -> onActualizar { it.copy(discoDuro = nuevo) } },
                etiqueta = "Disco duro",
                modifier = Modifier.fillMaxWidth()
            )
            CampoTexto(
                valor = servicio.unidadOptica,
                onCambio = { nuevo -> onActualizar { it.copy(unidadOptica = nuevo) } },
                etiqueta = "Unidad óptica",
                modifier = Modifier.fillMaxWidth()
            )
            CampoTexto(
                valor = servicio.sistemaOperativo,
                onCambio = { nuevo -> onActualizar { it.copy(sistemaOperativo = nuevo) } },
                etiqueta = "Sistema operativo",
                modifier = Modifier.fillMaxWidth()
            )
        }

        TarjetaSeccion(
            titulo = "Periféricos",
            descripcion = "Solo si el equipo tiene monitor y teclado aparte"
        ) {
            CampoTexto(
                valor = servicio.monitor,
                onCambio = { nuevo -> onActualizar { it.copy(monitor = nuevo) } },
                etiqueta = "Monitor",
                modifier = Modifier.fillMaxWidth()
            )
            CampoTexto(
                valor = servicio.serialMonitor,
                onCambio = { nuevo -> onActualizar { it.copy(serialMonitor = nuevo) } },
                etiqueta = "Serial monitor",
                mayusculas = KeyboardCapitalization.Characters,
                modifier = Modifier.fillMaxWidth()
            )
            CampoTexto(
                valor = servicio.teclado,
                onCambio = { nuevo -> onActualizar { it.copy(teclado = nuevo) } },
                etiqueta = "Teclado",
                modifier = Modifier.fillMaxWidth()
            )
            CampoTexto(
                valor = servicio.serialTeclado,
                onCambio = { nuevo -> onActualizar { it.copy(serialTeclado = nuevo) } },
                etiqueta = "Serial teclado",
                mayusculas = KeyboardCapitalization.Characters,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}
