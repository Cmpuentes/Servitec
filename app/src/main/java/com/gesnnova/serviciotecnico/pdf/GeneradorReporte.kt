package com.gesnnova.serviciotecnico.pdf

import android.content.Context
import com.gesnnova.serviciotecnico.modelo.EstadoEquipo
import com.gesnnova.serviciotecnico.modelo.TipoEquipo
import com.gesnnova.serviciotecnico.pdf.coordenadas.CamposAsistencia
import com.gesnnova.serviciotecnico.pdf.coordenadas.CamposInventario
import com.tom_roush.pdfbox.pdmodel.PDDocument
import com.tom_roush.pdfbox.pdmodel.PDPageContentStream
import com.tom_roush.pdfbox.pdmodel.font.PDFont
import com.tom_roush.pdfbox.pdmodel.font.PDType0Font
import com.tom_roush.pdfbox.pdmodel.graphics.image.JPEGFactory
import com.tom_roush.pdfbox.pdmodel.graphics.image.PDImageXObject
import com.tom_roush.pdfbox.pdmodel.graphics.state.PDExtendedGraphicsState
import com.tom_roush.pdfbox.util.Matrix
import java.io.File
import java.time.format.DateTimeFormatter

private data class FirmasPdf(
    val tecnico: PDImageXObject?,
    val backup: PDImageXObject?,
    val prestamo: PDImageXObject?,
    val aceptacion: PDImageXObject?,
    val inventario: PDImageXObject?
)

object GeneradorReporte {

    private const val PLANTILLA = "plantilla_formatos.pdf"
    private const val FUENTE = "fuentes/Arimo-Regular.ttf"

    /**
     * Genera el reporte. Con borrador = true, cada página lleva la marca "BORRADOR"
     * y se guarda aparte, con un nombre fijo por servicio, para no llenar la carpeta
     * de vistas previas.
     */
    fun generar(
        context: Context,
        datos: DatosReporte,
        borrador: Boolean = false,
        nombreBorrador: String = "Borrador"
    ): File{

        val casoSeguro = datos.numeroCaso.replace(Regex("[^A-Za-z0-9_-]"), "_").ifBlank { "sin_caso" }
        val salida = if (borrador) {
            File(context.filesDir, "reportes/borradores/$nombreBorrador.pdf")
        } else {
            File(context.filesDir, "reportes/Reporte_${casoSeguro}_${datos.tiempos.fecha}.pdf")
        }
        salida.parentFile?.mkdirs()

        context.assets.open(PLANTILLA).use { entrada ->
            PDDocument.load(entrada).use { documento ->

                val fuente = context.assets.open(FUENTE).use { PDType0Font.load(documento, it) }

                val firmas = FirmasPdf(
                    tecnico = cargarFirma(documento, datos.tecnico.firma),
                    backup = cargarFirma(documento, datos.firmas.backup.archivo),
                    prestamo = cargarFirma(documento, datos.firmas.prestamo.archivo),
                    aceptacion = cargarFirma(documento, datos.firmas.aceptacion.archivo),
                    inventario = cargarFirma(documento, datos.firmas.inventario.archivo)
                )

                val anexos = mutableListOf<EntradaAnexo>()

                //Página 1: Asistencia
                PDPageContentStream(documento, documento.getPage(0), PDPageContentStream.AppendMode.APPEND, true, true).use { cs ->
                    llenarAsistencia(cs, datos, fuente, firmas, anexos)
                }

                // Página 2: Inventario
                PDPageContentStream(documento, documento.getPage(1), PDPageContentStream.AppendMode.APPEND, true, true).use { cs ->
                    llenarInventario(cs, datos, fuente, firmas, anexos)
                }

                // Anexo de textos
                agregarAnexoTextos(documento, fuente, datos.numeroCaso, anexos)

                // Anexo fotográfico
                val fotos = datos.fotos
                    .filter { it.archivo.exists() }
                    .map { foto ->
                        val imagen = foto.archivo.inputStream().use { JPEGFactory.createFromStream(documento, it) }
                        FotoAnexo(imagen, foto.leyenda)
                    }
                agregarAnexoFotos(documento, fuente, datos.numeroCaso, fotos)

                if (borrador) marcarBorrador(documento, fuente)

                documento.save(salida)
            }
        }

        return salida
    }

    /** Escribe "BORRADOR" en diagonal, en gris semitransparente, sobre todas las páginas. */
    private fun marcarBorrador(documento: PDDocument, fuente: PDFont) {
        val transparencia = PDExtendedGraphicsState().apply { setNonStrokingAlphaConstant(0.15f) }
        val texto = "BORRADOR"
        val tamano = 90f

        documento.pages.forEach { pagina ->
            val caja = pagina.mediaBox
            val anchoTexto = fuente.getStringWidth(texto) / 1000 * tamano
            PDPageContentStream(documento, pagina, PDPageContentStream.AppendMode.APPEND, true, true).use { cs ->
                cs.setGraphicsStateParameters(transparencia)
                cs.setNonStrokingColor(0.5f, 0.5f, 0.5f)
                cs.beginText()
                cs.setFont(fuente, tamano)
                // Girar 45° alrededor del centro de la página y centrar el texto sobre esa línea
                val matriz = Matrix.getRotateInstance(Math.toRadians(45.0), caja.width / 2, caja.height / 2)
                matriz.translate(-anchoTexto / 2, -tamano / 3)
                cs.setTextMatrix(matriz)
                cs.showText(texto)
                cs.endText()
            }
        }
    }

    private fun llenarAsistencia(
        cs: PDPageContentStream,
        datos: DatosReporte,
        fuente: PDFont,
        firmas: FirmasPdf,
        anexos: MutableList<EntradaAnexo>

    ){
        val c = CamposAsistencia

        //Encabezado
        escribirTexto(cs, c.referenciaCaso, datos.numeroCaso, fuente)
        escribirTexto(cs, c.serieDeEquipo, datos.equipo.serial, fuente)
        escribirTexto(cs, c.marcaModelo, "${datos.equipo.marca} ${datos.equipo.modelo}", fuente)

        //Fecha separada
        val fecha = datos.tiempos.fecha
        escribirTexto(cs, c.dia, "%02d".format(fecha.dayOfMonth), fuente)
        escribirTexto(cs, c.mes, "%02d".format(fecha.monthValue), fuente)
        escribirTexto(cs, c.anio, fecha.year.toString(), fuente)

        // Hora opcional: solo se escribe si existe
        datos.tiempos.horaLlegada?.let {
            escribirTexto(cs, c.horaLlegada, "%02d".format(it.hour), fuente)
            escribirTexto(cs, c.minutoLlegada, "%02d".format(it.minute), fuente)
        }

        //Hora de salida: igual que la llegada
        datos.tiempos.horaSalida?.let {
            escribirTexto(cs, c.horaSalida, "%02d".format(it.hour), fuente)
            escribirTexto(cs, c.minutoSalida, "%02d".format(it.minute), fuente)
        }

        //Tiempo de intervención
        datos.tiempos.tiempoIntervencion?.let {
            escribirTexto(cs, c.tiempoIntervencion, it, fuente)
        }

        //Datos de empresa (cliente)
        escribirTexto(cs, c.empresa, datos.cliente.empresa, fuente)
        escribirTexto(cs, c.personaContacto, datos.cliente.contacto, fuente)
        escribirTexto(cs, c.direccionCiudad, "${datos.cliente.direccion}, ${datos.cliente.ciudad}", fuente)
        escribirTexto(cs, c.nit, datos.cliente.nit, fuente)

        //Datos ténico
        escribirTexto(cs, c.nombreTecnico, datos.tecnico.nombre, fuente)
        escribirTexto(cs, c.motivoAsistencia, datos.tipoServicio?.texto ?: "", fuente)

        //Texto multilinea con anexo
        if (!escribirTexto(cs, c.diagnostico, datos.trabajo.diagnostico, fuente)){
            anexos.add(EntradaAnexo("VI. Diagnóstico", datos.trabajo.diagnostico))
        }

        if (!escribirTexto(cs, c.trabajoRealizado, datos.trabajo.trabajoRealizado, fuente)){
            anexos.add(EntradaAnexo("IX. Trabajos realizados", datos.trabajo.trabajoRealizado))
        }

        if (!escribirTexto(cs, c.observaciones, datos.trabajo.observaciones, fuente)){
            anexos.add(EntradaAnexo("X. Observaciones", datos.trabajo.observaciones))
        }

        //Casillas
        marcarSiNo(cs, datos.preVisita.claveOriginalSo, c.sistemaOperativoSi, c.sistemaOperativoNo)
        marcarSiNo(cs, datos.preVisita.mediosInstalacion, c.mediosInstalacionSi, c.mediosInstalacionNo)
        marcarSiNo(cs, datos.preVisita.licenciasAplicaciones, c.aplicacionesReinstalarSi, c.aplicacionesReinstalarNo)
        marcarSiNo(cs, datos.preVisita.copiaSeguridad, c.copiaSeguridadSi, c.copiaSeguridadNo)

        marcarSiNo(cs, datos.preVisita.confirmaBackup, c.backUpInformacionSi, c.backUpInformacionNo)
        //Firma con su cedula
        estamparImagen(cs, c.backUpInformacionFirma, firmas.backup)
        escribirTexto(cs, c.backUpInformacionCc, datos.firmas.backup.cedula, fuente)

        //Equipo en prestamo
        marcarSiNo(cs, datos.condiciones.equipoPrestamo, c.equipoPrestamoSi, c.equipoPrestamoNo)
        //Firma con su cedula
        estamparImagen(cs, c.equipoPrestamoFirma, firmas.prestamo)
        escribirTexto(cs, c.equipoPrestamoCc, datos.firmas.prestamo.cedula, fuente)

        //Funcionalidad del equipo
        marcarSiNo(cs, datos.condiciones.confirmaFuncionalidad, c.funcionalidadEquipoSi, c.funcionalidadEquipoNo)

        //Calificaciones
        marcarCalificacion(cs, datos.calificaciones.satisfaccionGlobal, c.satisfaccionGlobal)
        marcarCalificacion(cs, datos.calificaciones.atencionTecnico, c.atencionTecnico)
        marcarCalificacion(cs, datos.calificaciones.problemaSolucionado, c.problemaSolucionado)
        marcarCalificacion(cs, datos.calificaciones.tiempoRespuesta, c.tiempoRespuesta)

        //Firmas
        estamparImagen(cs, c.firmaCliente, firmas.aceptacion)
        escribirTexto(cs, c.nombreCliente, datos.firmas.aceptacion.nombre, fuente)
        escribirTexto(cs, c.ccCliente, datos.firmas.aceptacion.cedula, fuente)

        estamparImagen(cs, c.firmaTecnico, firmas.tecnico)
        escribirTexto(cs, c.nombreTec, datos.tecnico.nombre, fuente)
        escribirTexto(cs, c.ccTecnico, datos.tecnico.cedula, fuente)
    }

    private fun llenarInventario(
        cs: PDPageContentStream,
        datos: DatosReporte,
        fuente: PDFont,
        firmas: FirmasPdf,
        anexos: MutableList<EntradaAnexo>
    ){
        val c = CamposInventario
        //Encabezado
        escribirTexto(cs, c.empresa, datos.cliente.empresa, fuente)
        escribirTexto(cs, c.noTicket, datos.numeroCaso, fuente)

        //Nombre de usuario
        escribirTexto(cs, c.nombreUsuario, datos.cliente.contacto, fuente)

        //Fecha
        val formato = DateTimeFormatter.ofPattern("dd/MM/yyyy")
        escribirTexto(cs, c.fecha, datos.tiempos.fecha.format(formato), fuente)

        //Equipo
        marcarSiNo(cs, datos.equipo.tipo?.let { it == TipoEquipo.PORTATIL }, c.portatil, c.pc)

        //Serial
        escribirTexto(cs, c.serialNumber, datos.equipo.serial, fuente)

        //Marca
        escribirTexto(cs, c.marca, datos.equipo.marca, fuente)

        //Procesador
        escribirTexto(cs, c.procesador, datos.equipo.procesador, fuente)

        //Memoria RAM
        escribirTexto(cs, c.memoriaRam, datos.equipo.memoriaRam, fuente)

        //Unidad optica
        escribirTexto(cs, c.unidadOptica, datos.equipo.unidadOptica, fuente)

        //Monitor
        escribirTexto(cs, c.monitor, datos.equipo.monitor, fuente)

        //teclado
        escribirTexto(cs, c.teclado, datos.equipo.teclado, fuente)

        //Modelo
        escribirTexto(cs, c.modelo, datos.equipo.modelo, fuente)

        //Disco duro
        escribirTexto(cs, c.discoDuro, datos.equipo.discoDuro, fuente)

        //Sistema operativo
        escribirTexto(cs, c.sOperativo, datos.equipo.sistemaOperativo, fuente)

        //Sereial monitor
        escribirTexto(cs, c.serialMonitor, datos.equipo.serialMonitor, fuente)

        //Serial teclado
        escribirTexto(cs, c.serialTeclado, datos.equipo.serialTeclado, fuente)

        //Antivirus
        escribirTexto(cs, c.antivirus, datos.checklist.antivirus, fuente)

        //Casillas
        marcarSiNo(cs, datos.checklist.antivirusCorporativo, c.antivirusCorporativoSi, c.antivirusCorporativoNo)
        escribirTexto(cs, c.otroAntivirus, datos.checklist.antivirusOtroNombre, fuente)
        marcarSiNo(cs, datos.checklist.antivirusOtro, c.otroAntivirusSi, c.otroAntivirusNo)
        marcarSiNo(cs, datos.checklist.limpiezaVirus, c.limpiezaDeVirusSi, c.limpiezaDeVirusNo)
        marcarSiNo(cs, datos.checklist.limpiezaInternaExterna.realizado, c.limpiezaInternaExternaSi, c.limpiezaInternaExternaNo)
        marcarSiNo(cs, datos.checklist.limpiezaInternaExterna.foto, c.limpiezaInternaExternaFotoSi, c.limpiezaInternaExternaFotoNo)
        marcarSiNo(cs, datos.checklist.parchesRevisionSo.realizado, c.aplicacionesParcheSi, c.aplicacionesParcheNo)
        marcarSiNo(cs, datos.checklist.parchesRevisionSo.foto, c.aplicacionesParcheFotoSi, c.aplicacionesParcheFotoNo)
        marcarSiNo(cs, datos.checklist.desfragmentacion.realizado, c.desfragmentacionDiscoSi, c.desfragmentacionDiscoNo)
        marcarSiNo(cs, datos.checklist.desfragmentacion.foto, c.desfragmentacionDiscoFotoSi, c.desfragmentacionDiscoFotoNo)
        marcarSiNo(cs, datos.checklist.pruebaUefi.realizado, c.pruebaUefiSi, c.pruebaUefiNo)
        marcarSiNo(cs, datos.checklist.pruebaUefi.foto, c.pruebaUefiFotoSi, c.pruebaUefiFotoNo)
        marcarSiNo(cs, datos.checklist.actualizacionDrivers.realizado, c.actualizacionDriverSi, c.actualizacionDriverNo)
        marcarSiNo(cs, datos.checklist.actualizacionDrivers.foto, c.actualizacionDriverFotoSi, c.actualizacionDriverFotoNo)
        marcarSiNo(cs, datos.checklist.eliminacionTemporales.realizado, c.eliminacionTemporalesSi, c.eliminacionTemporalesNo)
        marcarSiNo(cs, datos.checklist.eliminacionTemporales.foto, c.eliminacionTemporalesFotoSi, c.eliminacionTemporalesFotoNo)
        marcarSiNo(cs, datos.checklist.limpiezaVentiladores.realizado, c.limpiezaVentiladoresSi, c.limpiezaVentiladoresNo)
        marcarSiNo(cs, datos.checklist.limpiezaVentiladores.foto, c.limpiezaVentiladoresFotoSi, c.limpiezaVentiladoresFotoNo)
        marcarSiNo(cs, datos.checklist.diagnosticoAsesoria.realizado, c.diagnosticoAsesoriaSi, c.diagnosticoAsesoriaNo)
        marcarSiNo(cs, datos.checklist.diagnosticoAsesoria.foto, c.diagnosticoAsesoriaFotoSi, c.diagnosticoAsesoriaFotoNo)
        marcarSiNo(cs, datos.checklist.revisionArranque.realizado, c.revisionAplicacionesSi, c.revisionAplicacionesNo)
        marcarSiNo(cs, datos.checklist.revisionArranque.foto, c.revisionAplicacionesFotoSi, c.revisionAplicacionesFotoNo)
        marcarSiNo(cs, datos.checklist.estadoEquipo?.let { it == EstadoEquipo.OPERABLE }, c.equipoOperableSi, c.equipoOperableNo)

        // Observaciones: las propias de inventario o, si no hay, las mismas de asistencia
        val obsInventario = datos.trabajo.observacionesInventario ?: datos.trabajo.observaciones

        if (!escribirTexto(cs, c.observaciones, obsInventario, fuente)) {
            if (anexos.none { it.texto == obsInventario }) {
                anexos.add(EntradaAnexo("Observaciones (Inventario)", obsInventario))
            }
        }

        //Firmas
        estamparImagen(cs, c.firmaCliente, firmas.inventario)
        escribirTexto(cs, c.nombreCliente, datos.firmas.inventario.nombre, fuente)

        estamparImagen(cs, c.firmaTecnico, firmas.tecnico)
    }
}