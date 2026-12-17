package com.gesnnova.serviciotecnico.ui.servicio

import android.graphics.Bitmap
import android.net.Uri
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.gesnnova.serviciotecnico.data.local.ServicioEntity
import com.gesnnova.serviciotecnico.data.repositorio.AjustesRepositorio
import com.gesnnova.serviciotecnico.data.repositorio.FirmaRepositorio
import com.gesnnova.serviciotecnico.data.repositorio.FotoRepositorio
import com.gesnnova.serviciotecnico.data.repositorio.ReporteRepositorio
import com.gesnnova.serviciotecnico.modelo.EstadoServicio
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
    private val firmaRepositorio: FirmaRepositorio,
    private val fotoRepositorio: FotoRepositorio,
    private val ajustesRepositorio: AjustesRepositorio
    ): ViewModel() {

    private val id: Long = savedStateHandle.toRoute<RutaServicio>().id
    private var guardadoPendiente: Job? = null

    // El estado del servicio solo se recalcula cuando ya llegaron las firmas y tus datos.
    // Si no, al abrir un servicio se calcularía con datos incompletos y se guardaría un estado equivocado.
    private var firmasCargadas = false
    private var tecnicoCargado = false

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
                sincronizarEstado()
            }
        }

        // Las firmas sí se observan siempre: al firmar o borrar, la pantalla se actualiza sola
        viewModelScope.launch {
            firmaRepositorio.observar(id).collect { firmas ->
                _estado.update { it.copy(firmas = firmas) }
                firmasCargadas = true
                sincronizarEstado()
            }
        }

        // Tus datos de Ajustes también cuentan para poder finalizar
        viewModelScope.launch {
            ajustesRepositorio.ajustes.collect { tecnico ->
                _estado.update { it.copy(tecnico = tecnico) }
                tecnicoCargado = true
                sincronizarEstado()
            }
        }

        // Igual con las fotos: al agregar, mover o borrar, la lista se actualiza sola
        viewModelScope.launch {
            fotoRepositorio.observar(id).collect { fotos ->
                _estado.update { it.copy(fotos = fotos) }
            }
        }
    }

    fun actualizar(cambio: (ServicioEntity) -> ServicioEntity) {
        val actual = _estado.value.servicio ?: return
        var nuevo = cambio(actual)
        // Modificar un servicio finalizado lo reabre: habrá que finalizarlo de nuevo
        if (nuevo.estado == EstadoServicio.FINALIZADO) nuevo = nuevo.copy(estado = EstadoServicio.EN_PROGRESO)
        _estado.update { it.copy(servicio = nuevo) }
        if (!sincronizarEstado()) programarGuardado(nuevo)
    }

    /** Las firmas y las fotos no pasan por actualizar(), pero también modifican el reporte. */
    private fun marcarCambio() = actualizar { it }

    /**
     * Recalcula el estado según lo que falta y lo guarda si cambió.
     * Devuelve true si guardó. Un servicio FINALIZADO no se toca aquí: solo actualizar() lo reabre.
     */
    private fun sincronizarEstado(): Boolean {
        if (!firmasCargadas || !tecnicoCargado) return false
        val estado = _estado.value
        val servicio = estado.servicio ?: return false
        if (servicio.estado == EstadoServicio.FINALIZADO) return false
        val calculado = calcularEstado(estado.faltantes)
        if (calculado == servicio.estado) return false
        val actualizado = servicio.copy(estado = calculado)
        _estado.update { it.copy(servicio = actualizado) }
        programarGuardado(actualizado)
        return true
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
            val resultado = runCatching { reporteRepositorio.generar(servicio, borrador = true) }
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
        marcarCambio()
    }

    fun actualizarFirmante(tipo: TipoFirma, nombre: String, cedula: String) {
        firmaRepositorio.actualizarFirmante(id, tipo, nombre.trim(), cedula.trim())
        marcarCambio()
    }

    fun borrarFirma(tipo: TipoFirma) {
        firmaRepositorio.borrar(id, tipo)
        marcarCambio()
    }

    // ---------------- Fotos de evidencia ----------------

    fun agregarFotos(origenes: List<Uri>) {
        if (origenes.isEmpty()) return
        _estado.update { it.copy(procesandoFotos = it.procesandoFotos + origenes.size) }
        marcarCambio()
        viewModelScope.launch {
            val agregadas = fotoRepositorio.agregar(id, origenes)
            _estado.update {
                it.copy(
                    procesandoFotos = (it.procesandoFotos - origenes.size).coerceAtLeast(0),
                    mensaje = if (agregadas < origenes.size) "No se pudieron leer ${origenes.size - agregadas} foto(s)" else it.mensaje
                )
            }
        }
    }

    fun actualizarLeyenda(fotoId: Long, leyenda: String) {
        fotoRepositorio.actualizarLeyenda(fotoId, leyenda)
        marcarCambio()
    }

    fun moverFoto(fotoId: Long, direccion: Int) {
        fotoRepositorio.mover(id, fotoId, direccion)
        marcarCambio()
    }

    fun eliminarFoto(fotoId: Long) {
        fotoRepositorio.eliminar(fotoId)
        marcarCambio()
    }

    fun archivoParaCamara() = fotoRepositorio.archivoParaCamara()

    // ---------------- Finalizar ----------------

    /**
     * Si falta algo, muestra la lista. Si está completo, genera el reporte final,
     * marca el servicio como FINALIZADO y guarda la ruta del PDF.
     */
    fun finalizar() {
        val estado = _estado.value
        val servicio = estado.servicio ?: return
        if (estado.finalizando) return
        if (estado.faltantes.isNotEmpty()) {
            _estado.update { it.copy(mostrarFaltantes = true) }
            return
        }
        _estado.update { it.copy(finalizando = true) }
        viewModelScope.launch {
            val resultado = runCatching { reporteRepositorio.generar(servicio, borrador = false) }
            val archivo = resultado.getOrNull()
            if (archivo != null) {
                val finalizado = servicio.copy(estado = EstadoServicio.FINALIZADO, rutaPdf = archivo.path)
                guardadoPendiente?.cancel()
                guardadoPendiente = null
                servicioRepositorio.actualizarServicio(finalizado)
                _estado.update { it.copy(servicio = finalizado, finalizando = false, reporteFinal = archivo) }
            } else {
                _estado.update {
                    it.copy(
                        finalizando = false,
                        mensaje = "No se pudo generar el reporte: ${resultado.exceptionOrNull()?.message}"
                    )
                }
            }
        }
    }

    fun cerrarFaltantes() = _estado.update { it.copy(mostrarFaltantes = false) }

    fun irAFaltante(paso: PasoServicio) = _estado.update { it.copy(mostrarFaltantes = false, pasoActual = paso) }

    fun reporteFinalMostrado() = _estado.update { it.copy(reporteFinal = null) }

    // La pantalla avisa que ya abrió el PDF o mostró el mensaje, para no repetirlo
    fun pdfAbierto() = _estado.update { it.copy(pdfListo = null) }
    fun mensajeMostrado() = _estado.update { it.copy(mensaje = null) }
}
