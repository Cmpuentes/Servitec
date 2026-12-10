package com.gesnnova.serviciotecnico.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.gesnnova.serviciotecnico.pdf.TipoServicio
import java.time.LocalDate

enum class EstadoServicio{EN_PROGRESO, PENDIENTE_FIRMAS, FINALIZADO}

@Entity(tableName = "servicios")
data class ServicioEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val estado: EstadoServicio = EstadoServicio.EN_PROGRESO,
    val numeroCaso: String = "",
    val empresa: String = "",
    val nit: String = "",
    val contacto: String = "",
    val cedulaContacto: String = "",
    val direccion: String = "",
    val ciudad: String = "",
    val tipoServicio: TipoServicio? = null,
    val fecha: LocalDate = LocalDate.now(),
    val creadoEn: Long = System.currentTimeMillis(),
    val actualizadoEn: Long = System.currentTimeMillis()
)