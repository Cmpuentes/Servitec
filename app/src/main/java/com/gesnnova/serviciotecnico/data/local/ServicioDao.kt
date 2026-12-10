package com.gesnnova.serviciotecnico.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface  ServicioDao{

    @Insert
    suspend fun insertar(servicio: ServicioEntity):Long

    @Update
    suspend fun actualizar(servicio: ServicioEntity)

    @Delete suspend fun eliminar(servicio: ServicioEntity)

    @Query("SELECT * FROM servicios ORDER BY actualizadoEn DESC")
    fun observarTodos(): Flow<List<ServicioEntity>>

    @Query("SELECT * FROM servicios WHERE id = :id")
    fun observarPorId(id: Long): Flow<ServicioEntity?>

}