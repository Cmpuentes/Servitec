package com.gesnnova.serviciotecnico.ui.servicio.pasos

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.gesnnova.serviciotecnico.data.local.ServicioEntity
import com.gesnnova.serviciotecnico.modelo.TipoFirma
import com.gesnnova.serviciotecnico.ui.componentes.PreguntaSiNo
import com.gesnnova.serviciotecnico.ui.componentes.TarjetaSeccion
import com.gesnnova.serviciotecnico.ui.servicio.AccionesFirma
import com.gesnnova.serviciotecnico.ui.servicio.Actualizar

@Composable
fun PasoPrevisita(servicio: ServicioEntity, onActualizar: Actualizar, firmas: AccionesFirma){

    Column (
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ){
        TarjetaSeccion(
            titulo = "Disponible antes de la visita",
            descripcion = "El cliente indica si cuenta con:"
        ){
            PreguntaSiNo(
                pregunta = "1. Clave original del sistema operativo",
                valor = servicio.claveOriginalSo,
                onCambio = { nuevo -> onActualizar { it.copy(claveOriginalSo = nuevo) } }
            )

            PreguntaSiNo(
                pregunta = "2. Medios de instalación compatibles",
                valor = servicio.mediosInstalacion,
                onCambio = { nuevo -> onActualizar { it.copy(mediosInstalacion = nuevo) } }
            )

            PreguntaSiNo(
                pregunta = "3. Aplicaciones a reinstalar (licencias originales)",
                valor = servicio.licenciasAplicaciones,
                onCambio = { nuevo -> onActualizar { it.copy(licenciasAplicaciones = nuevo) } }
            )

            PreguntaSiNo(
                pregunta = "4. Copia de seguridad",
                valor = servicio.copiaSeguridad,
                onCambio = { nuevo -> onActualizar { it.copy(copiaSeguridad = nuevo) } }
            )
        }

        TarjetaSeccion(
            titulo = "Copia de seguridad de la información",
            descripcion = "El cliente indica si cuenta con:"
        ) {
            PreguntaSiNo(
                pregunta = "¿El usuario confirma tener backup de información antes de visita técnica?",
                valor = servicio.confirmaBackup,
                onCambio = { nuevo -> onActualizar { it.copy(confirmaBackup = nuevo) } }
            )
            SeccionFirmaCliente(
                titulo = "Firma del cliente (backup)",
                tipo = TipoFirma.BACKUP,
                acciones = firmas
            )
        }
    }
}