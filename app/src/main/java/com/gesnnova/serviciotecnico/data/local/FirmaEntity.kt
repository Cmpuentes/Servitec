package com.gesnnova.serviciotecnico.data.local

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import com.gesnnova.serviciotecnico.modelo.OrigenFirma
import com.gesnnova.serviciotecnico.modelo.TipoFirma

/**
 * Una firma del cliente. Cada servicio tiene como máximo una firma de cada tipo,
 * por eso la llave es la pareja (servicioId, tipo).
 * Si se borra el servicio, sus firmas se borran solas (CASCADE).
 */
@Entity(
    tableName = "firmas",
    primaryKeys = ["servicioId", "tipo"],
    foreignKeys = [
        ForeignKey(
            entity = ServicioEntity::class,
            parentColumns = ["id"],
            childColumns = ["servicioId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("servicioId")]
)
data class FirmaEntity(
    val servicioId: Long,
    val tipo: TipoFirma,
    val ruta: String,            // PNG transparente en la carpeta interna
    val origen: OrigenFirma,
    val nombre: String,          // Quien firmó (prellenado con el contacto)
    val cedula: String,
    val firmadaEn: Long = System.currentTimeMillis()
)
