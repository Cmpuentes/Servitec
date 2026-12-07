package com.gesnnova.serviciotecnico.pdf.coordenadas

import android.content.Context
import com.tom_roush.pdfbox.pdmodel.PDDocument
import com.tom_roush.pdfbox.pdmodel.PDPageContentStream
import java.io.File

object VerificadorCajas {

    private const val PLANTILLA = "plantilla_formatos.pdf"

    fun generar(context: Context): File{
        // Archivo de salida con otro nombre para no pisar la cuadrícula
        val salida = File(context.filesDir, "calibracion/caja.pdf")
        salida.parentFile?.mkdirs()

        context.assets.open(PLANTILLA).use { entrada ->
            PDDocument.load(entrada).use{ documento ->
                val pagina = documento.getPage(0) //página 1

                PDPageContentStream(documento, pagina, PDPageContentStream.AppendMode.APPEND, true, true).use { cs ->
                    cs.setStrokingColor(1f, 0f, 0f)  // rojo
                    cs.setLineWidth(0.8f)

                    // Aquí es donde se usa tu función
                    CamposAsistencia.campos.forEach { caja ->
                        dibujarCaja(cs, caja)
                    }
                }
                documento.save(salida)
            }
        }
        return salida
    }
}