package com.gesnnova.serviciotecnico.data.local

import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.PrimaryKey
import com.gesnnova.serviciotecnico.modelo.EstadoEquipo
import com.gesnnova.serviciotecnico.modelo.EstadoServicio
import com.gesnnova.serviciotecnico.modelo.TipoEquipo
import com.gesnnova.serviciotecnico.modelo.TipoServicio
import com.gesnnova.serviciotecnico.pdf.ItemChecklist
import java.time.LocalDate
import java.time.LocalTime

@Entity(tableName = "servicios")
data class ServicioEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val estado: EstadoServicio = EstadoServicio.EN_PROGRESO,

    //Datos generales
    val numeroCaso: String = "",
    val tipoServicio: TipoServicio? = null,

    //Cliente
    val empresa: String = "",
    val nit: String = "",
    val contacto: String = "",
    val cedulaContacto: String = "",
    val direccion: String = "",
    val ciudad: String = "",

    //Tiempos
    val fecha: LocalDate = LocalDate.now(),
    val horaLlegada: LocalTime? = null,
    val horaSalida: LocalTime? = null,

    //Equipo
    val tipoEquipo: TipoEquipo? = null,
    val serial: String = "",
    val marca: String = "",
    val modelo: String = "",
    val procesador: String = "",
    val memoriaRam: String = "",
    val discoDuro: String = "",
    val unidadOptica: String = "",
    val sistemaOperativo: String = "",
    val monitor: String = "",
    val serialMonitor: String = "",
    val teclado: String = "",
    val serialTeclado: String = "",

    //Pre-visita (VIII)
    val claveOriginalSo: Boolean? = null,
    val mediosInstalacion: Boolean? = null,
    val licenciasAplicaciones: Boolean? = null,
    val copiaSeguridad: Boolean? = null,
    val confirmaBackup: Boolean? = null,

    //Trabajo
    val diagnostico: String = "",
    val trabajoRealizado: String = "",
    val observaciones: String = "",
    val observacionesInventario: String? = null,

    //Condiciones generales
    val equipoPrestamo: Boolean? = null,
    val confirmaFuncionalidad: Boolean? = null,

    //Calificaciones
    val satisfaccionGlobal: Int? = null,
    val atencionTecnico: Int? = null,
    val problemaSolucionado: Int? = null,
    val tiempoRespuesta: Int? = null,

    //Checklist
    val antivirusCorporativo: Boolean? = null,
    val antivirusOtro: Boolean? = null,
    val antivirus: String = "", //<- dato del antivirus
    val antivirusOtroNombre: String = "",
    val limpiezaVirus: Boolean? = null,
    @Embedded(prefix = "limpieza_") val limpiezaInternaExterna: ItemChecklist = ItemChecklist(),
    @Embedded(prefix = "parches_") val parchesRevisionSo: ItemChecklist = ItemChecklist(),
    @Embedded(prefix = "desfrag_") val desfragmentacion: ItemChecklist = ItemChecklist(),
    @Embedded(prefix = "uefi_") val pruebaUefi: ItemChecklist = ItemChecklist(),
    @Embedded(prefix = "drivers_") val actualizacionDrivers: ItemChecklist = ItemChecklist(),
    @Embedded(prefix = "temporales_") val eliminacionTemporales: ItemChecklist = ItemChecklist(),
    @Embedded(prefix = "ventiladores_") val limpiezaVentiladores: ItemChecklist = ItemChecklist(),
    @Embedded(prefix = "asesoria_") val diagnosticoAsesoria: ItemChecklist = ItemChecklist(),
    @Embedded(prefix = "arranque_") val revisionArranque: ItemChecklist = ItemChecklist(),
    val estadoEquipo: EstadoEquipo? = null,

    //Reporte final (null hasta finalizar)
    val rutaPdf: String? = null,

    //Control
    val creadoEn: Long = System.currentTimeMillis(),
    val actualizadoEn: Long = System.currentTimeMillis()
)