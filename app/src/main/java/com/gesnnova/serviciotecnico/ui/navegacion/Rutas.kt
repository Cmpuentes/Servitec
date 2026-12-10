package com.gesnnova.serviciotecnico.ui.navegacion

import kotlinx.serialization.Serializable

@Serializable object RutaHistorial
@Serializable object RutaAjustes
@Serializable object RutaCalibracion
@Serializable data class RutaServicio(val id: Long)