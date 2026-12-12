package com.gesnnova.serviciotecnico.ui.historial

import com.gesnnova.serviciotecnico.data.local.ServicioEntity

data class HistorialUiState(
    val servicios: List<ServicioEntity> = emptyList(),
    val cargando: Boolean = true
)