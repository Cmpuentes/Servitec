package com.gesnnova.serviciotecnico.ui.servicio

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.gesnnova.serviciotecnico.data.local.ServicioEntity
import com.gesnnova.serviciotecnico.data.repositorio.ServicioRepositorio
import com.gesnnova.serviciotecnico.ui.navegacion.RutaServicio
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ServicioViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val servicioRepositorio: ServicioRepositorio
    ): ViewModel() {

    private val id: Long = savedStateHandle.toRoute<RutaServicio>().id
    private var guardadoPendiente: Job? = null

    private val _estado = MutableStateFlow(ServicioUiState())
    val estado: StateFlow<ServicioUiState> = _estado.asStateFlow()

    init {
        viewModelScope.launch {
            val servicio = servicioRepositorio.observarServicio(id).first()

            if (servicio == null){
                _estado.update {
                    it.copy(
                        cargando = false,
                        noEncontrado = true
                    )
                }
            }else{
                _estado.update {
                    it.copy(
                        servicio = servicio,
                        cargando = false
                    )
                }
            }
        }
    }

    fun actualizar(cambio: (ServicioEntity) -> ServicioEntity) {
        val actual = _estado.value.servicio ?: return
        val nuevo = cambio(actual)
        _estado.update { it.copy(servicio = nuevo) }
        programarGuardado(nuevo)
    }

    private fun programarGuardado(servicio: ServicioEntity){
        guardadoPendiente?.cancel()
        guardadoPendiente = viewModelScope.launch {
            delay(500)
            servicioRepositorio.actualizarServicio(servicio)
            guardadoPendiente = null
        }
    }

    override fun onCleared() {
        if (guardadoPendiente != null) {
            _estado.value.servicio?.let { servicioRepositorio.guardarEnSegundoPlano(it) }
        }
    }

    fun siguientePaso(){
        val actual = _estado.value.pasoActual
        val siguiente = PasoServicio.entries.getOrNull(actual.ordinal + 1) ?: return
        _estado.update { it.copy(pasoActual = siguiente) }
    }
    fun anteriorPaso(){
        val actual = _estado.value.pasoActual
        val anterior = PasoServicio.entries.getOrNull(actual.ordinal - 1) ?: return
        _estado.update { it.copy(pasoActual = anterior) }
    }

    fun irAPaso(paso: PasoServicio) {
        _estado.update { it.copy(pasoActual = paso) }
    }
}

