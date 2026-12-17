package com.gesnnova.serviciotecnico.data.repositorio

import android.content.Context
import com.gesnnova.serviciotecnico.data.local.ServicioDao
import com.gesnnova.serviciotecnico.data.local.ServicioEntity
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ServicioRepositorio @Inject constructor(
    @ApplicationContext private val context: Context,
    private val servicioDao: ServicioDao
){

    private val scopeApp = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    fun observarServicios(): Flow<List<ServicioEntity>> = servicioDao.observarTodos()

    fun observarServicio(id: Long): Flow<ServicioEntity?> = servicioDao.observarPorId(id)

    suspend fun crearServicio(): Long = servicioDao.insertar(ServicioEntity())

    suspend fun actualizarServicio(servicio: ServicioEntity) =
        servicioDao.actualizar(servicio.copy(actualizadoEn = System.currentTimeMillis()))

    /**
     * Borra el servicio con todo lo suyo: sus firmas y fotos en la base de datos
     * (las borra el CASCADE), su carpeta de archivos y sus PDF.
     */
    suspend fun eliminarServicio(servicio: ServicioEntity) = withContext(Dispatchers.IO) {
        servicioDao.eliminar(servicio)
        File(context.filesDir, "servicios/${servicio.id}").deleteRecursively()
        servicio.rutaPdf?.let { File(it).delete() }
        File(context.filesDir, "reportes/borradores/Borrador_${servicio.id}.pdf").delete()
    }

    fun guardarEnSegundoPlano(servicio: ServicioEntity) {
        scopeApp.launch { actualizarServicio(servicio) }
    }
}
