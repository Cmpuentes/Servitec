package com.gesnnova.serviciotecnico.ui.ajustes

import android.graphics.Bitmap
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.gesnnova.serviciotecnico.data.repositorio.AjustesRepositorio
import com.gesnnova.serviciotecnico.data.repositorio.FirmaRepositorio
import com.gesnnova.serviciotecnico.modelo.OrigenFirma
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AjustesViewModel @Inject constructor(
    private val ajustesRepositorio: AjustesRepositorio,
    private val firmaRepositorio: FirmaRepositorio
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

        // La firma sí se observa siempre: al firmar o borrar, la pantalla se actualiza sola.
        // El nombre y la cédula se cargan una sola vez para no pisar lo que se está escribiendo.
        viewModelScope.launch {
            ajustesRepositorio.ajustes
                .map { it.rutaFirma }
                .distinctUntilChanged()
                .collect { ruta ->
                    _estado.update { it.copy(rutaFirma = ruta, tieneFirma = ruta != null) }
                }
        }
    }

    // El origen no se guarda para la firma del técnico: solo hay una y la configuras tú
    @Suppress("UNUSED_PARAMETER")
    fun guardarFirma(imagen: Bitmap, origen: OrigenFirma) = firmaRepositorio.guardarFirmaTecnico(imagen)

    fun borrarFirma() = firmaRepositorio.borrarFirmaTecnico()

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