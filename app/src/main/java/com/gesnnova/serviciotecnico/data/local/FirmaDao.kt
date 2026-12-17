package com.gesnnova.serviciotecnico.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Query
import androidx.room.Upsert
import com.gesnnova.serviciotecnico.modelo.TipoFirma
import kotlinx.coroutines.flow.Flow

@Dao
interface FirmaDao {

    @Query("SELECT * FROM firmas WHERE servicioId = :servicioId")
    fun observarPorServicio(servicioId: Long): Flow<List<FirmaEntity>>

    @Query("SELECT * FROM firmas WHERE servicioId = :servicioId")
    suspend fun obtenerPorServicio(servicioId: Long): List<FirmaEntity>

    @Query("SELECT * FROM firmas WHERE servicioId = :servicioId AND tipo = :tipo")
    suspend fun obtener(servicioId: Long, tipo: TipoFirma): FirmaEntity?

    // Inserta, o reemplaza si ya existe una firma con la misma llave (servicioId, tipo)
    @Upsert
    suspend fun guardar(firma: FirmaEntity)

    @Delete
    suspend fun eliminar(firma: FirmaEntity)
}
