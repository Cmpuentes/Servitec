package com.gesnnova.serviciotecnico.data.local

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * Una foto de evidencia. Las fotos son libres: no pertenecen a ninguna actividad
 * del checklist. Si se borra el servicio, sus fotos se borran solas (CASCADE).
 */
@Entity(
    tableName = "fotos",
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
data class FotoEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val servicioId: Long,
    val ruta: String,          // JPEG comprimido en la carpeta interna
    val leyenda: String = "",  // Texto libre; vacía = "Evidencia N" en el PDF
    val orden: Int,            // Posición en el anexo fotográfico
    val tomadaEn: Long = System.currentTimeMillis()
)
