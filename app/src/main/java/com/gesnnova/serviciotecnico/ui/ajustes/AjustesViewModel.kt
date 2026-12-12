package com.gesnnova.serviciotecnico.ui.ajustes

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.gesnnova.serviciotecnico.data.repositorio.AjustesRepositorio
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AjustesViewModel @Inject constructor(
    private val ajustesRepositorio: AjustesRepositorio
): ViewModel() {

    private val _estado = MutableStateFlow(AjustesUiState())
    val estado : StateFlow<AjustesUiState> = _estado.asStateFlow()

    init {
        viewModelScope.launch {
            val ajustes = ajustesRepositorio.ajustes.first()
            _estado.update {
                it.copy(
                    nombre = ajustes.nombre,
                    cedula = ajustes.cedula,
                    tieneFirma = ajustes.rutaFirma != null,
                    cargando = false
                )
            }
        }
    }

    fun onNombreCambio(nombre: String){
        _estado.update { it.copy(nombre = nombre, guardado = false) }
    }

    fun onCedulaCambio(cedula: String){
        _estado.update { it.copy(cedula = cedula, guardado = false) }
    }

    fun guardar(){
        viewModelScope.launch {
            ajustesRepositorio.guardarNombre(estado.value.nombre.trim())
            ajustesRepositorio.guardarCedula(estado.value.cedula.trim())
            _estado.update { it.copy(guardado = true) }
        }
    }
}