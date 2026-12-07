package com.gesnnova.serviciotecnico.pdf.coordenadas

import android.content.Context
import android.graphics.BitmapFactory
import com.gesnnova.serviciotecnico.pdf.EntradaAnexo
import com.gesnnova.serviciotecnico.pdf.FotoAnexo
import com.gesnnova.serviciotecnico.pdf.agregarAnexoFotos
import com.gesnnova.serviciotecnico.pdf.agregarAnexoTextos
import com.gesnnova.serviciotecnico.pdf.encerrarEnCirculo
import com.gesnnova.serviciotecnico.pdf.escribirTexto
import com.gesnnova.serviciotecnico.pdf.estamparImagen
import com.gesnnova.serviciotecnico.pdf.marcarX
import com.tom_roush.pdfbox.pdmodel.PDDocument
import com.tom_roush.pdfbox.pdmodel.PDPageContentStream
import com.tom_roush.pdfbox.pdmodel.font.PDType0Font
import com.tom_roush.pdfbox.pdmodel.graphics.image.JPEGFactory
import com.tom_roush.pdfbox.pdmodel.graphics.image.LosslessFactory
import java.io.File

object GeneradorPrueba {

    private const val PLANTILLA = "plantilla_formatos.pdf"

    fun generar(context: Context): File {
        // Archivo de salida con otro nombre para no pisar la cuadrícula
        val salida = File(context.filesDir, "calibracion/caja.pdf")
        salida.parentFile?.mkdirs()

        context.assets.open(PLANTILLA).use { entrada ->
            PDDocument.load(entrada).use{ documento ->
                val fuente = PDType0Font.load(documento, context.assets.open("fuentes/Arimo-Regular.ttf"))
                val bitmap = BitmapFactory.decodeStream(context.assets.open("pruebas/firma_prueba.png"))
                val imagen = LosslessFactory.createFromImage(documento, bitmap)
                val foto = JPEGFactory.createFromStream(documento, context.assets.open("pruebas/foto1.jpg"))
                val anexos = mutableListOf<EntradaAnexo>()
                val pagina = documento.getPage(0) //página 1

                PDPageContentStream(documento, pagina, PDPageContentStream.AppendMode.APPEND, true, true).use { cs ->

                    val texto = "Probando las cajitas de Charlie, vamos a ver como funciona en " +
                            "la prueba, espero que todo salga bien, pero esta prueba es muy importante para el " +
                            "proyecto que estoy realizando, sigamosle metiendo texto porque debemos serciorarnos de que esto esté" +
                            "funcionando bien y se distribua de buena forma en todos los renglones."

                    val textoLargo = texto.repeat(4)

                    if (!escribirTexto(cs, CamposAsistencia.diagnostico, texto, fuente)) {
                        anexos.add(EntradaAnexo("VI. Diagnóstico", texto))
                    }

                    if (!escribirTexto(cs, CamposAsistencia.trabajoRealizado, texto, fuente)) {
                        anexos.add(EntradaAnexo("IX. Trabajos realizados", texto))
                    }

                    if (!escribirTexto(cs, CamposAsistencia.observaciones, textoLargo, fuente)) {
                        anexos.add(EntradaAnexo("X. Observaciones", textoLargo))
                    }


                    // X en varias casillas
                    listOf(
                        CamposAsistencia.sistemaOperativoSi,
                        CamposAsistencia.mediosInstalacionNo,
                        CamposAsistencia.aplicacionesReinstalarSi,
                        CamposAsistencia.copiaSeguridadSi,
                        CamposAsistencia.backUpInformacionSi,
                        CamposAsistencia.equipoPrestamoNo,
                        CamposAsistencia.funcionalidadEquipoSi
                    ).forEach { caja -> marcarX(cs, caja) }

                    // Un círculo por cada pregunta de calificación
                    encerrarEnCirculo(cs, CamposAsistencia.satisfaccionGlobalServicio5)
                    encerrarEnCirculo(cs, CamposAsistencia.atencionDelTecnico4)
                    encerrarEnCirculo(cs, CamposAsistencia.problemaSolucionado5)
                    encerrarEnCirculo(cs, CamposAsistencia.respuestaSolicitud3)
                }

                PDPageContentStream(documento, documento.getPage(0), PDPageContentStream.AppendMode.APPEND, true, true).use { cs ->

                    val texto = "Probando las cajitas de Charlie, vamos a ver como funciona en " +
                            "la prueba, espero que todo salga bien, pero esta prueba es muy importante para el " +
                            "proyecto que estoy realizando, sigamosle metiendo texto porque debemos serciorarnos de que esto esté" +
                            "funcionando bien y se distribua de buena forma en todos los renglones. Un poquito más para ver como se " +
                            "comporta esta vaina en el observaciines del segundo formato, esperemos que todo salga bien, si se ajusta el tamaño," +
                            " sigamosle metiendo texto para ver como se comprta"

                    val textoLargo = texto.repeat(4)

                    if (!escribirTexto(cs, CamposAsistencia.observaciones, textoLargo, fuente)) {
                        anexos.add(EntradaAnexo("X. Observaciones", textoLargo))
                    }
                }

                // ---------- Página 2: Inventario ----------
                PDPageContentStream(documento, documento.getPage(1), PDPageContentStream.AppendMode.APPEND, true, true).use { cs ->

                    listOf(
                        CamposInventario.portatil,
                        CamposInventario.antivirusCorporativoSi,
                        CamposInventario.pruebaUefiSi,
                        CamposInventario.pruebaUefiFotoSi,
                        CamposInventario.limpiezaVentiladoresSi,
                        CamposInventario.limpiezaVentiladoresFotoNo,
                        CamposInventario.equipoOperableSi
                    ).forEach { caja -> marcarX(cs, caja) }
                }

                //Para las firmas
                PDPageContentStream(documento, documento.getPage(0), PDPageContentStream.AppendMode.APPEND, true, true).use { cs ->

                    listOf(
                        CamposAsistencia.firmaTecnico
                    ).forEach { caja -> estamparImagen(cs, caja, imagen) }
                }

                PDPageContentStream(documento, documento.getPage(1), PDPageContentStream.AppendMode.APPEND, true, true).use { cs ->

                    listOf(
                        CamposInventario.firmaTecnico
                    ).forEach { caja -> estamparImagen(cs, caja, imagen) }
                }
                val fotos = List(5) { i ->
                    FotoAnexo(foto, "Evidencia de prueba, limpieza de nalgas peludas ${i + 1}")
                }
                agregarAnexoTextos(documento, fuente, "INC000123456", anexos)
                agregarAnexoFotos(documento, fuente, "INC000123456", fotos)
                documento.save(salida)
            }
        }
        return salida
    }
}