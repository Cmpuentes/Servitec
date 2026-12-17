package com.gesnnova.serviciotecnico.ui.servicio

import android.graphics.Bitmap
import com.gesnnova.serviciotecnico.data.local.FirmaEntity
import com.gesnnova.serviciotecnico.data.local.ServicioEntity
import com.gesnnova.serviciotecnico.modelo.OrigenFirma
import com.gesnnova.serviciotecnico.modelo.TipoFirma
import java.io.File

typealias Actualizar = ((ServicioEntity) -> ServicioEntity) -> Unit

enum class PasoServicio(val titulo: String){
    GENERALES("Datos generales"),
    EQUIPO("Equipo"),
    PREVISITA("Pre-visita"),
    TRABAJO("Trabajo"),
    CIERRE("Cierre")
}

data class ServicioUiState(
    val servicio: ServicioEntity? = null,
    val cargando: Boolean = true,
    val noEncontrado: Boolean = false,
    val pasoActual: PasoServicio = PasoServicio.GENERALES,
    val generandoPdf: Boolean = false,
    val pdfListo: File? = null,      // PDF recién generado, pendiente de abrir
    val mensaje: String? = null,     // Aviso para mostrar una vez (por ejemplo, un error)
    val firmas: Map<TipoFirma, FirmaEntity> = emptyMap()
)

/**
 * Todo lo que necesitan los pasos para manejar las firmas del cliente:
 * las firmas actuales y qué hacer al firmar, cambiar el firmante o borrar.
 */
class AccionesFirma(
    val firmas: Map<TipoFirma, FirmaEntity>,
    val onFirmar: (TipoFirma, Bitmap, OrigenFirma) -> Unit,
    val onFirmante: (TipoFirma, String, String) -> Unit,
    val onBorrar: (TipoFirma) -> Unit
)