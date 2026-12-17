package com.gesnnova.serviciotecnico.ui.servicio.pasos

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.gesnnova.serviciotecnico.modelo.TipoFirma
import com.gesnnova.serviciotecnico.ui.componentes.CampoTexto
import com.gesnnova.serviciotecnico.ui.componentes.firma.CampoFirma
import com.gesnnova.serviciotecnico.ui.servicio.AccionesFirma

/**
 * Una firma del cliente con su firmante.
 * El nombre y la cédula aparecen cuando ya hay firma: vienen prellenados
 * con los del contacto y se pueden cambiar si firma otra persona.
 */
@Composable
fun SeccionFirmaCliente(
    titulo: String,
    tipo: TipoFirma,
    acciones: AccionesFirma
) {
    val firma = acciones.firmas[tipo]

    Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        CampoFirma(
            titulo = titulo,
            ruta = firma?.ruta,
            onFirmar = { bitmap, origen -> acciones.onFirmar(tipo, bitmap, origen) },
            onBorrar = { acciones.onBorrar(tipo) }
        )

        if (firma != null) {
            // Estado local: el campo muestra lo que se escribe, sin esperar la ida y vuelta
            // a la base de datos (así no salta el cursor). Se reinicia con cada firma nueva.
            var nombre by rememberSaveable(firma.firmadaEn) { mutableStateOf(firma.nombre) }
            var cedula by rememberSaveable(firma.firmadaEn) { mutableStateOf(firma.cedula) }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                CampoTexto(
                    valor = nombre,
                    onCambio = {
                        nombre = it
                        acciones.onFirmante(tipo, nombre, cedula)
                    },
                    etiqueta = "Nombre de quien firma",
                    mayusculas = KeyboardCapitalization.Words,
                    modifier = Modifier.weight(1.4f)
                )
                CampoTexto(
                    valor = cedula,
                    onCambio = {
                        cedula = it
                        acciones.onFirmante(tipo, nombre, cedula)
                    },
                    etiqueta = "Cédula",
                    teclado = KeyboardType.Number,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}
