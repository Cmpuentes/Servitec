package com.gesnnova.serviciotecnico.data.repositorio

import android.content.Context
import com.gesnnova.serviciotecnico.data.local.ServicioEntity
import com.gesnnova.serviciotecnico.pdf.GeneradorReporte
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext
import java.io.File
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Une el servicio, sus firmas, los datos del técnico y el generador del PDF.
 * El ViewModel solo pide "genera el reporte de este servicio".
 */
@Singleton
class ReporteRepositorio @Inject constructor(
    @ApplicationContext private val context: Context,
    private val ajustesRepositorio: AjustesRepositorio,
    private val firmaRepositorio: FirmaRepositorio,
    private val fotoRepositorio: FotoRepositorio
) {
    /** borrador = true: vista previa con marca de agua. false: reporte final. */
    suspend fun generar(servicio: ServicioEntity, borrador: Boolean): File = withContext(Dispatchers.IO) {
        val tecnico = ajustesRepositorio.ajustes.first()
        val firmas = firmaRepositorio.obtener(servicio.id)
        val fotos = fotoRepositorio.obtener(servicio.id)
        GeneradorReporte.generar(
            context = context,
            datos = servicio.aDatosReporte(tecnico, firmas, fotos),
            borrador = borrador,
            nombreBorrador = "Borrador_${servicio.id}"
        )
    }
}
