package com.gesnnova.serviciotecnico.ui.servicio

import android.graphics.Bitmap
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.gesnnova.serviciotecnico.data.local.ServicioEntity
import com.gesnnova.serviciotecnico.data.repositorio.FirmaRepositorio
import com.gesnnova.serviciotecnico.data.repositorio.ReporteRepositorio
import com.gesnnova.serviciotecnico.modelo.OrigenFirma
import com.gesnnova.serviciotecnico.modelo.TipoFirma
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
    private val servicioRepositorio: ServicioRepositorio,
    private val reporteRepositorio: ReporteRepositorio,
    private val firmaRepositorio: FirmaRepositorio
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

        // Las firmas sí se observan siempre: al firmar o borrar, la pantalla se actualiza sola
        viewModelScope.launch {
            firmaRepositorio.observar(id).collect { firmas ->
                _estado.update { it.copy(firmas = firmas) }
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

    fun generarPdf() {
        val servicio = _estado.value.servicio ?: return
        if (_estado.value.generandoPdf) return   // evita generar dos veces con un doble toque

        _estado.update { it.copy(generandoPdf = true) }
        viewModelScope.launch {
            // runCatching atrapa cualquier error para mostrarlo en vez de cerrar la app
            val resultado = runCatching { reporteRepositorio.generar(servicio) }
            _estado.update {
                it.copy(
                    generandoPdf = false,
                    pdfListo = resultado.getOrNull(),
                    mensaje = resultado.exceptionOrNull()?.let { e -> "No se pudo generar el PDF: ${e.message}" }
                )
            }
        }
    }

    // ---------------- Firmas del cliente ----------------

    fun guardarFirma(tipo: TipoFirma, imagen: Bitmap, origen: OrigenFirma) {
        val servicio = _estado.value.servicio ?: return
        // El firmante arranca con los datos del contacto
        firmaRepositorio.guardar(
            servicioId = id,
            tipo = tipo,
            imagen = imagen,
            origen = origen,
            nombre = servicio.contacto,
            cedula = servicio.cedulaContacto
        )
    }

    fun actualizarFirmante(tipo: TipoFirma, nombre: String, cedula: String) =
        firmaRepositorio.actualizarFirmante(id, tipo, nombre.trim(), cedula.trim())

    fun borrarFirma(tipo: TipoFirma) = firmaRepositorio.borrar(id, tipo)

    // La pantalla avisa que ya abrió el PDF o mostró el mensaje, para no repetirlo
    fun pdfAbierto() = _estado.update { it.copy(pdfListo = null) }
    fun mensajeMostrado() = _estado.update { it.copy(mensaje = null) }
}
