package com.gesnnova.serviciotecnico.ui.ajustes

data class AjustesUiState(
    val nombre: String = "",
    val cedula: String = "",
    val tieneFirma: Boolean = false,
    val rutaFirma: String? = null,
    val cargando: Boolean = false,
    val guardado: Boolean = false
){
    val puedeGuardar: Boolean
        get() = nombre.isNotBlank() && cedula.isNotBlank()
}