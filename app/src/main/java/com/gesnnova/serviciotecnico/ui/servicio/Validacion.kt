package com.gesnnova.serviciotecnico.ui.servicio

import com.gesnnova.serviciotecnico.data.local.FirmaEntity
import com.gesnnova.serviciotecnico.data.local.ServicioEntity
import com.gesnnova.serviciotecnico.data.repositorio.AjustesTecnico
import com.gesnnova.serviciotecnico.modelo.EstadoServicio
import com.gesnnova.serviciotecnico.modelo.TipoFirma
import com.gesnnova.serviciotecnico.modelo.TipoServicio
import java.io.File

/**
 * Algo que falta para poder finalizar.
 * [paso] = dónde se corrige (null = en Ajustes). [esFirma] distingue los estados.
 */
data class Faltante(
    val texto: String,
    val paso: PasoServicio?,
    val esFirma: Boolean = false
)

/**
 * Revisa todo lo obligatorio para el reporte final.
 * Lo opcional (ítems VIII, calificaciones, periféricos, fotos) no se revisa.
 */
fun validarServicio(
    s: ServicioEntity,
    firmas: Map<TipoFirma, FirmaEntity>,
    tecnico: AjustesTecnico
): List<Faltante> = buildList {

    // Pequeñas funciones locales para que cada regla quepa en una línea
    fun falta(condicion: Boolean, texto: String, paso: PasoServicio?) {
        if (condicion) add(Faltante(texto, paso))
    }
    fun faltaFirma(tipo: TipoFirma, texto: String, paso: PasoServicio) {
        val firma = firmas[tipo]
        if (firma == null || !File(firma.ruta).exists()) add(Faltante(texto, paso, esFirma = true))
    }

    // ---------- Datos generales ----------
    val g = PasoServicio.GENERALES
    falta(s.numeroCaso.isBlank(), "Número de caso", g)
    falta(s.tipoServicio == null, "Tipo de servicio (preventivo o correctivo)", g)
    falta(s.empresa.isBlank(), "Empresa del cliente", g)
    falta(s.contacto.isBlank(), "Persona de contacto", g)
    falta(s.cedulaContacto.isBlank(), "Cédula del contacto", g)
    falta(s.horaLlegada == null, "Hora de llegada", g)

    // ---------- Equipo ----------
    val e = PasoServicio.EQUIPO
    falta(s.tipoEquipo == null, "Tipo de equipo (portátil o PC)", e)
    falta(s.serial.isBlank(), "Serial del equipo", e)
    falta(s.marca.isBlank(), "Marca del equipo", e)
    falta(s.modelo.isBlank(), "Modelo del equipo", e)

    // ---------- Pre-visita ----------
    val p = PasoServicio.PREVISITA
    falta(s.confirmaBackup == null, "Respuesta sobre el backup de información", p)
    faltaFirma(TipoFirma.BACKUP, "Firma del cliente (backup)", p)

    // ---------- Trabajo ----------
    val t = PasoServicio.TRABAJO
    falta(s.diagnostico.isBlank(), "Diagnóstico", t)
    falta(s.trabajoRealizado.isBlank(), "Trabajos realizados", t)
    if (s.tipoServicio == TipoServicio.PREVENTIVO) {
        // En preventivo todas las actividades se hacen: ninguna puede quedar sin responder
        falta(s.antivirusCorporativo != true && s.antivirusOtro != true, "Antivirus (corporativo u otro)", t)
        val sinResponder = listOf(
            s.limpiezaVirus,
            s.limpiezaInternaExterna.realizado, s.parchesRevisionSo.realizado,
            s.desfragmentacion.realizado, s.pruebaUefi.realizado,
            s.actualizacionDrivers.realizado, s.eliminacionTemporales.realizado,
            s.limpiezaVentiladores.realizado, s.diagnosticoAsesoria.realizado,
            s.revisionArranque.realizado
        ).count { it == null }
        falta(sinResponder > 0, "$sinResponder actividad(es) del checklist sin responder", t)
    }

    // ---------- Cierre ----------
    val c = PasoServicio.CIERRE
    falta(s.equipoPrestamo == null, "Respuesta sobre equipo en préstamo", c)
    faltaFirma(TipoFirma.PRESTAMO, "Firma del cliente (préstamo)", c)
    falta(s.confirmaFuncionalidad == null, "Confirmación de funcionalidad del equipo", c)
    faltaFirma(TipoFirma.ACEPTACION, "Firma de aceptación del cliente", c)
    falta(s.estadoEquipo == null, "Estado del equipo (operable o no)", c)
    faltaFirma(TipoFirma.INVENTARIO, "Firma del cliente (inventario)", c)
    falta(s.horaSalida == null, "Hora de salida", c)

    // ---------- Ajustes (tus datos) ----------
    falta(tecnico.nombre.isBlank(), "Tu nombre (en Ajustes)", null)
    falta(tecnico.cedula.isBlank(), "Tu cédula (en Ajustes)", null)
    if (tecnico.rutaFirma == null || !File(tecnico.rutaFirma).exists()) {
        add(Faltante("Tu firma (en Ajustes)", null, esFirma = true))
    }
}

/** El estado se deduce de lo que falta. FINALIZADO solo lo asigna el botón Finalizar. */
fun calcularEstado(faltantes: List<Faltante>): EstadoServicio = when {
    faltantes.any { !it.esFirma } -> EstadoServicio.EN_PROGRESO
    faltantes.isNotEmpty() -> EstadoServicio.PENDIENTE_FIRMAS
    else -> EstadoServicio.LISTO
}
