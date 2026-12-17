package com.gesnnova.serviciotecnico.ui.historial

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.gesnnova.serviciotecnico.data.local.ServicioEntity
import com.gesnnova.serviciotecnico.data.repositorio.ServicioRepositorio
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class HistorialViewModel @Inject constructor(
    private val servicioRepositorio: ServicioRepositorio
) : ViewModel() {

    val estado: StateFlow<HistorialUiState> = servicioRepositorio.observarServicios()
        .map { servicios -> HistorialUiState(servicios = servicios, cargando = false) }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = HistorialUiState()
        )

    fun crearServicio(onCreado: (Long) -> Unit){
        viewModelScope.launch {
            val id = servicioRepositorio.crearServicio()
            onCreado(id)
        }
    }

    fun eliminarServicio(servicio: ServicioEntity) {
        viewModelScope.launch { servicioRepositorio.eliminarServicio(servicio) }
    }
}