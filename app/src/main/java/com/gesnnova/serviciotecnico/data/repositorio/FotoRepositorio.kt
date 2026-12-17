package com.gesnnova.serviciotecnico.data.repositorio

import android.content.Context
import android.net.Uri
import com.gesnnova.serviciotecnico.data.local.FotoDao
import com.gesnnova.serviciotecnico.data.local.FotoEntity
import com.gesnnova.serviciotecnico.data.local.prepararFoto
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import java.io.File
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Guarda las fotos de evidencia: el JPEG en la carpeta del servicio y sus datos en Room.
 * Mismo esquema que las firmas: scope propio para terminar aunque se salga de la
 * pantalla, y un Mutex para que las escrituras vayan en orden.
 */
@Singleton
class FotoRepositorio @Inject constructor(
    @ApplicationContext private val context: Context,
    private val fotoDao: FotoDao
) {
    private val scopeApp = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val mutex = Mutex()

    fun observar(servicioId: Long): Flow<List<FotoEntity>> = fotoDao.observarPorServicio(servicioId)

    suspend fun obtener(servicioId: Long): List<FotoEntity> =
        mutex.withLock { fotoDao.obtenerPorServicio(servicioId) }

    /** Archivo temporal donde la cámara deja la foto antes de procesarla. */
    fun archivoParaCamara(): File =
        File(context.filesDir, "tmp/camara_${System.currentTimeMillis()}.jpg").apply { parentFile?.mkdirs() }

    /**
     * Procesa y agrega fotos al final del anexo, en el orden recibido.
     * Devuelve cuántas se agregaron. Borra los temporales de la cámara al terminar.
     */
    suspend fun agregar(servicioId: Long, origenes: List<Uri>): Int = withContext(Dispatchers.IO) {
        var agregadas = 0
        for (origen in origenes) {
            val destino = File(context.filesDir, "servicios/$servicioId/fotos/foto_${System.currentTimeMillis()}_$agregadas.jpg")
            val ok = runCatching { prepararFoto(context, origen, destino) }.getOrDefault(false)
            if (ok) {
                mutex.withLock {
                    fotoDao.insertar(
                        FotoEntity(
                            servicioId = servicioId,
                            ruta = destino.path,
                            orden = fotoDao.siguienteOrden(servicioId)
                        )
                    )
                }
                agregadas++
            }
        }
        // Los temporales de la cámara ya no hacen falta
        File(context.filesDir, "tmp").listFiles()?.forEach { it.delete() }
        agregadas
    }

    fun actualizarLeyenda(id: Long, leyenda: String) {
        scopeApp.launch {
            mutex.withLock {
                val foto = fotoDao.obtener(id) ?: return@withLock
                fotoDao.actualizar(foto.copy(leyenda = leyenda))
            }
        }
    }

    /** Sube (-1) o baja (+1) una foto una posición, intercambiándola con su vecina. */
    fun mover(servicioId: Long, id: Long, direccion: Int) {
        scopeApp.launch {
            mutex.withLock {
                val fotos = fotoDao.obtenerPorServicio(servicioId)
                val indice = fotos.indexOfFirst { it.id == id }
                if (indice < 0) return@withLock
                val vecina = fotos.getOrNull(indice + direccion) ?: return@withLock
                fotoDao.intercambiarOrden(fotos[indice], vecina)
            }
        }
    }

    fun eliminar(id: Long) {
        scopeApp.launch {
            mutex.withLock {
                val foto = fotoDao.obtener(id) ?: return@withLock
                fotoDao.eliminar(foto)
                File(foto.ruta).delete()
            }
        }
    }
}
