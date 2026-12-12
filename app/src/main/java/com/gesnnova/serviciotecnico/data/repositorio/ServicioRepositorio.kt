package com.gesnnova.serviciotecnico.data.repositorio

import com.gesnnova.serviciotecnico.data.local.ServicioDao
import com.gesnnova.serviciotecnico.data.local.ServicioEntity
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ServicioRepositorio @Inject constructor(
    private val servicioDao: ServicioDao
){
    fun observarServicios(): Flow<List<ServicioEntity>> = servicioDao.observarTodos()

    fun observarServicio(id: Long): Flow<ServicioEntity?> = servicioDao.observarPorId(id)

    suspend fun crearServicio(): Long = servicioDao.insertar(ServicioEntity())

    suspend fun actualizarServicio(servicio: ServicioEntity) = servicioDao.actualizar(servicio)

    suspend fun eliminarServicio(servicio: ServicioEntity) = servicioDao.eliminar(servicio)
}
