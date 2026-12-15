package com.gesnnova.serviciotecnico.ui.servicio

import com.gesnnova.serviciotecnico.data.local.ServicioEntity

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
)