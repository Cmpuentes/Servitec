package com.gesnnova.serviciotecnico.ui.servicio

import android.graphics.Bitmap
import android.net.Uri
import com.gesnnova.serviciotecnico.data.local.FirmaEntity
import com.gesnnova.serviciotecnico.data.local.FotoEntity
import com.gesnnova.serviciotecnico.data.local.ServicioEntity
import com.gesnnova.serviciotecnico.data.repositorio.AjustesTecnico
import com.gesnnova.serviciotecnico.modelo.OrigenFirma
import com.gesnnova.serviciotecnico.modelo.TipoFirma
import java.io.File

typealias Actualizar = ((ServicioEntity) -> ServicioEntity) -> Unit

enum class PasoServicio(val titulo: String){
    GENERALES("Datos generales"),
    EQUIPO("Equipo"),
    PREVISITA("Pre-visita"),
    TRABAJO("Trabajo"),
    FOTOS("Fotos"),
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
    val firmas: Map<TipoFirma, FirmaEntity> = emptyMap(),
    val fotos: List<FotoEntity> = emptyList(),
    val procesandoFotos: Int = 0,    // Cuántas fotos se están preparando ahora
    val tecnico: AjustesTecnico = AjustesTecnico(),
    val mostrarFaltantes: Boolean = false,   // Diálogo con lo que falta para finalizar
    val finalizando: Boolean = false,
    val reporteFinal: File? = null           // Reporte recién finalizado: abrir o compartir
) {
    // Propiedad calculada: siempre coincide con lo que hay en pantalla
    val faltantes: List<Faltante>
        get() = servicio?.let { validarServicio(it, firmas, tecnico) } ?: emptyList()
}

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

/** Todo lo que necesita el paso de fotos: las fotos actuales y qué hacer con ellas. */
class AccionesFotos(
    val fotos: List<FotoEntity>,
    val procesando: Int,
    val onAgregar: (List<Uri>) -> Unit,
    val onLeyenda: (Long, String) -> Unit,
    val onMover: (Long, Int) -> Unit,      // -1 sube, +1 baja
    val onEliminar: (Long) -> Unit,
    val archivoParaCamara: () -> java.io.File
)
