package com.gesnnova.serviciotecnico.data.repositorio

import android.content.Context
import android.graphics.Bitmap
import com.gesnnova.serviciotecnico.data.local.FirmaDao
import com.gesnnova.serviciotecnico.data.local.FirmaEntity
import com.gesnnova.serviciotecnico.data.local.guardarComoPng
import com.gesnnova.serviciotecnico.modelo.OrigenFirma
import com.gesnnova.serviciotecnico.modelo.TipoFirma
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import java.io.File
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Guarda y lee las firmas: la imagen como archivo PNG y sus datos en Room.
 *
 * Las escrituras corren en un scope propio que vive mientras viva la app,
 * así terminan aunque el usuario salga de la pantalla. El Mutex hace que se
 * ejecuten una tras otra, en el orden en que se pidieron.
 */
@Singleton
class FirmaRepositorio @Inject constructor(
    @ApplicationContext private val context: Context,
    private val firmaDao: FirmaDao,
    private val ajustesRepositorio: AjustesRepositorio
) {
    private val scopeApp = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val mutex = Mutex()

    // ---------------- Firmas del cliente ----------------

    fun observar(servicioId: Long): Flow<Map<TipoFirma, FirmaEntity>> =
        firmaDao.observarPorServicio(servicioId).map { lista -> lista.associateBy { it.tipo } }

    suspend fun obtener(servicioId: Long): Map<TipoFirma, FirmaEntity> =
        mutex.withLock { firmaDao.obtenerPorServicio(servicioId).associateBy { it.tipo } }

    /** Guarda o reemplaza una firma. Si ya existía, conserva su firmante. */
    fun guardar(
        servicioId: Long,
        tipo: TipoFirma,
        imagen: Bitmap,
        origen: OrigenFirma,
        nombre: String,
        cedula: String
    ) {
        scopeApp.launch {
            mutex.withLock {
                val anterior = firmaDao.obtener(servicioId, tipo)
                // Nombre con la hora: cada versión es un archivo nuevo, así la pantalla
                // nunca muestra una imagen vieja guardada en memoria.
                val archivo = File(
                    context.filesDir,
                    "servicios/$servicioId/firmas/${tipo.name.lowercase()}_${System.currentTimeMillis()}.png"
                )
                imagen.guardarComoPng(archivo)
                firmaDao.guardar(
                    FirmaEntity(
                        servicioId = servicioId,
                        tipo = tipo,
                        ruta = archivo.path,
                        origen = origen,
                        nombre = anterior?.nombre ?: nombre,
                        cedula = anterior?.cedula ?: cedula
                    )
                )
                anterior?.let { File(it.ruta).delete() }
            }
        }
    }

    fun actualizarFirmante(servicioId: Long, tipo: TipoFirma, nombre: String, cedula: String) {
        scopeApp.launch {
            mutex.withLock {
                val firma = firmaDao.obtener(servicioId, tipo) ?: return@withLock
                firmaDao.guardar(firma.copy(nombre = nombre, cedula = cedula))
            }
        }
    }

    fun borrar(servicioId: Long, tipo: TipoFirma) {
        scopeApp.launch {
            mutex.withLock {
                val firma = firmaDao.obtener(servicioId, tipo) ?: return@withLock
                firmaDao.eliminar(firma)
                File(firma.ruta).delete()
            }
        }
    }

    // ---------------- Firma del técnico ----------------

    fun guardarFirmaTecnico(imagen: Bitmap) {
        scopeApp.launch {
            mutex.withLock {
                val anterior = ajustesRepositorio.ajustes.first().rutaFirma
                val archivo = File(context.filesDir, "ajustes/firma_tecnico_${System.currentTimeMillis()}.png")
                imagen.guardarComoPng(archivo)
                ajustesRepositorio.guardarRutaFirma(archivo.path)
                anterior?.let { File(it).delete() }
            }
        }
    }

    fun borrarFirmaTecnico() {
        scopeApp.launch {
            mutex.withLock {
                val anterior = ajustesRepositorio.ajustes.first().rutaFirma
                ajustesRepositorio.guardarRutaFirma(null)
                anterior?.let { File(it).delete() }
            }
        }
    }
}
