package com.gesnnova.serviciotecnico.data.repositorio

import com.gesnnova.serviciotecnico.data.local.ServicioDao
import com.gesnnova.serviciotecnico.data.local.ServicioEntity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ServicioRepositorio @Inject constructor(
    private val servicioDao: ServicioDao,

){

    private val scopeApp = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    fun observarServicios(): Flow<List<ServicioEntity>> = servicioDao.observarTodos()

    fun observarServicio(id: Long): Flow<ServicioEntity?> = servicioDao.observarPorId(id)

    suspend fun crearServicio(): Long = servicioDao.insertar(ServicioEntity())

    suspend fun actualizarServicio(servicio: ServicioEntity) =
        servicioDao.actualizar(servicio.copy(actualizadoEn = System.currentTimeMillis()))

    suspend fun eliminarServicio(servicio: ServicioEntity) = servicioDao.eliminar(servicio)

    fun guardarEnSegundoPlano(servicio: ServicioEntity) {
        scopeApp.launch { actualizarServicio(servicio) }
    }
}
