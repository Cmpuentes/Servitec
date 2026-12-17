package com.gesnnova.serviciotecnico.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface FotoDao {

    @Query("SELECT * FROM fotos WHERE servicioId = :servicioId ORDER BY orden")
    fun observarPorServicio(servicioId: Long): Flow<List<FotoEntity>>

    @Query("SELECT * FROM fotos WHERE servicioId = :servicioId ORDER BY orden")
    suspend fun obtenerPorServicio(servicioId: Long): List<FotoEntity>

    @Query("SELECT * FROM fotos WHERE id = :id")
    suspend fun obtener(id: Long): FotoEntity?

    // La siguiente posición libre: una más que la última (o 0 si no hay fotos)
    @Query("SELECT COALESCE(MAX(orden) + 1, 0) FROM fotos WHERE servicioId = :servicioId")
    suspend fun siguienteOrden(servicioId: Long): Int

    @Insert
    suspend fun insertar(foto: FotoEntity): Long

    @Update
    suspend fun actualizar(foto: FotoEntity)

    @Delete
    suspend fun eliminar(foto: FotoEntity)

    // Intercambia la posición de dos fotos. @Transaction: o se guardan los dos cambios, o ninguno.
    @Transaction
    suspend fun intercambiarOrden(a: FotoEntity, b: FotoEntity) {
        actualizar(a.copy(orden = b.orden))
        actualizar(b.copy(orden = a.orden))
    }
}
