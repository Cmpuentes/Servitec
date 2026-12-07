package com.gesnnova.serviciotecnico.pdf

import android.content.Context
import java.io.File
import java.time.Duration
import java.time.LocalDate
import java.time.LocalTime

// =====================================================================
//  Modelo de datos del reporte.
//  Organizado por el SIGNIFICADO de cada dato, no por la página donde se
//  imprime: cada dato existe una sola vez y el generador lo imprime en
//  todas las cajas donde haga falta.
// =====================================================================

data class DatosReporte(
    val numeroCaso: String,                 // Referencia asistencia = No. Ticket
    val tipoServicio: TipoServicio,         // V. Motivo de la asistencia
    val cliente: Cliente,
    val tiempos: TiemposServicio,
    val equipo: Equipo,
    val tecnico: Tecnico,
    val preVisita: PreVisita = PreVisita(),
    val trabajo: Trabajo,
    val condiciones: CondicionesGenerales = CondicionesGenerales(),
    val calificaciones: Calificaciones = Calificaciones(),
    val checklist: Checklist = Checklist(),
    val firmas: FirmasCliente,
    val fotos: List<FotoReporte> = emptyList()
)

// ---------------------------------------------------------------------
//  Opciones fijas
// ---------------------------------------------------------------------

// Cada opción guarda el texto que se imprime en el formato.
enum class TipoServicio(val texto: String) {
    PREVENTIVO("Mantenimiento preventivo"),
    CORRECTIVO("Mantenimiento correctivo")
}

enum class TipoEquipo { PORTATIL, PC }

enum class EstadoEquipo { OPERABLE, NO_OPERABLE }

// ---------------------------------------------------------------------
//  Secciones
// ---------------------------------------------------------------------

data class Cliente(
    val empresa: String,
    val nit: String,
    val contacto: String,           // Persona contacto = Nombre Usuario
    val cedulaContacto: String,     // Valor inicial de las cédulas de las firmas
    val direccion: String,
    val ciudad: String
)

data class TiemposServicio(
    val fecha: LocalDate,
    val horaLlegada: LocalTime?,
    val horaSalida: LocalTime?
) {
    // Propiedad calculada: no se guarda, se obtiene cada vez que se pide
    val tiempoIntervencion: String?
        get() {
            if (horaLlegada == null || horaSalida == null) return null
            var minutos = Duration.between(horaLlegada, horaSalida).toMinutes()
            if (minutos < 0) minutos += 24 * 60   // la salida fue después de medianoche
            return "%02d:%02d".format(minutos / 60, minutos % 60)
        }
}

data class Equipo(
    val tipo: TipoEquipo?,
    val serial: String,
    val marca: String,
    val modelo: String,
    val procesador: String = "",
    val memoriaRam: String = "",
    val discoDuro: String = "",
    val unidadOptica: String = "",
    val sistemaOperativo: String = "",
    val monitor: String = "",
    val serialMonitor: String = "",
    val teclado: String = "",
    val serialTeclado: String = ""
)

data class Tecnico(
    val nombre: String,
    val cedula: String,
    val firma: File?
)

// VIII. El usuario asegura disponer PREVIO a la visita + pregunta de backup
data class PreVisita(
    val claveOriginalSo: Boolean? = null,       // 1. Del sistema operativo
    val mediosInstalacion: Boolean? = null,     // 2. Medios de instalación
    val licenciasAplicaciones: Boolean? = null, // 3. Aplicaciones a reinstalar
    val copiaSeguridad: Boolean? = null,        // 4. Copia de seguridad
    val confirmaBackup: Boolean? = null         // ¿Confirma tener backup? (firma 1)
)

data class Trabajo(
    val diagnostico: String,
    val trabajoRealizado: String,
    val observaciones: String,
    val observacionesInventario: String? = null   // null = usar las mismas
)

// XI. Condiciones generales
data class CondicionesGenerales(
    val equipoPrestamo: Boolean? = null,        // firma 2
    val confirmaFuncionalidad: Boolean? = null
)

data class Calificaciones(
    val satisfaccionGlobal: Int? = null,
    val atencionTecnico: Int? = null,
    val problemaSolucionado: Int? = null,
    val tiempoRespuesta: Int? = null
)

// Un ítem del checklist con su columna de fotos.
data class ItemChecklist(
    val realizado: Boolean? = null,
    val foto: Boolean? = null
)

// Checklist del formato de inventario
data class Checklist(
    // Sin columna de fotos
    val antivirusCorporativo: Boolean? = null,
    val antivirusOtro: Boolean? = null,
    val antivirus: String = "",
    val antivirusOtroNombre: String = "",
    val limpiezaVirus: Boolean? = null,

    // Con columna de fotos
    val limpiezaInternaExterna: ItemChecklist = ItemChecklist(),
    val parchesRevisionSo: ItemChecklist = ItemChecklist(),
    val desfragmentacion: ItemChecklist = ItemChecklist(),
    val pruebaUefi: ItemChecklist = ItemChecklist(),
    val actualizacionDrivers: ItemChecklist = ItemChecklist(),
    val eliminacionTemporales: ItemChecklist = ItemChecklist(),
    val limpiezaVentiladores: ItemChecklist = ItemChecklist(),
    val diagnosticoAsesoria: ItemChecklist = ItemChecklist(),
    val revisionArranque: ItemChecklist = ItemChecklist(),

    val estadoEquipo: EstadoEquipo? = null
)

// Quién firmó y con qué firma.
data class FirmaCliente(
    val archivo: File?,
    val nombre: String,
    val cedula: String
)

// Las cuatro firmas del cliente, cada una tomada en su momento.
data class FirmasCliente(
    val backup: FirmaCliente,        // Firma 1: confirmación de backup
    val prestamo: FirmaCliente,      // Firma 2: equipo en préstamo
    val aceptacion: FirmaCliente,    // Firma 3: aceptación del cliente
    val inventario: FirmaCliente     // Firma 4: formato de inventario
)

data class FotoReporte(val archivo: File, val leyenda: String)

//PARA PROBAR EL GENERADOR DE PDF
fun copiarAsset(context: Context, ruta: String): File {
    val destino = File(context.filesDir, "pruebas/${ruta.substringAfterLast("/")}")
    destino.parentFile?.mkdirs()
    context.assets.open(ruta).use { entrada ->
        destino.outputStream().use { salida -> entrada.copyTo(salida) }
    }
    return destino
}

fun datosDePrueba(context: Context): DatosReporte {
    val firma = copiarAsset(context, "pruebas/firma_prueba.png")
    val foto = copiarAsset(context, "pruebas/foto1.jpg")

    return DatosReporte(
        numeroCaso = "INC000123456",
        tipoServicio = TipoServicio.PREVENTIVO,
        cliente = Cliente(
            empresa = "Compañía Ñandú S.A.S.",
            nit = "900.123.456-7",
            contacto = "María Fernanda Pérez",
            cedulaContacto = "1.047.123.456",
            direccion = "Calle 30 # 17-45",
            ciudad = "Cartagena"
        ),
        tiempos = TiemposServicio(
            fecha = LocalDate.of(2026, 12, 4),
            horaLlegada = LocalTime.of(8, 30),
            horaSalida = LocalTime.of(11, 15)
        ),
        equipo = Equipo(
            tipo = TipoEquipo.PORTATIL,
            serial = "5CD1234XYZ",
            marca = "HP",
            modelo = "ProBook 450 G8",
            procesador = "Intel Core i5-1135G7",
            memoriaRam = "16 GB",
            discoDuro = "SSD 512 GB",
            sistemaOperativo = "Windows 11 Pro"
        ),
        tecnico = Tecnico(nombre = "Tu Nombre", cedula = "1.234.567.890", firma = firma),
        preVisita = PreVisita(
            claveOriginalSo = true, mediosInstalacion = false,
            licenciasAplicaciones = true, copiaSeguridad = true, confirmaBackup = true
        ),
        trabajo = Trabajo(
            diagnostico = "Equipo lento al iniciar y con ruido en el ventilador.",
            trabajoRealizado = "Limpieza interna y externa, actualización de drivers y eliminación de temporales. ".repeat(4),
            observaciones = "Se recomienda reemplazar la batería en el próximo mantenimiento."
        ),
        condiciones = CondicionesGenerales(equipoPrestamo = false, confirmaFuncionalidad = true),
        calificaciones = Calificaciones(5, 4, 5, 3),
        checklist = Checklist(
            antivirusCorporativo = true,
            limpiezaVirus = true,
            limpiezaInternaExterna = ItemChecklist(true, true),
            pruebaUefi = ItemChecklist(true, false),
            limpiezaVentiladores = ItemChecklist(true, true),
            estadoEquipo = EstadoEquipo.OPERABLE
        ),
        firmas = FirmasCliente(
            backup = FirmaCliente(firma, "María Fernanda Pérez", "1.047.123.456"),
            prestamo = FirmaCliente(firma, "María Fernanda Pérez", "1.047.123.456"),
            aceptacion = FirmaCliente(firma, "Carlos Ruiz", "73.456.789"),
            inventario = FirmaCliente(firma, "Carlos Ruiz", "73.456.789")
        ),
        fotos = List(5) { FotoReporte(foto, "Evidencia ${it + 1}") }
    )
}
