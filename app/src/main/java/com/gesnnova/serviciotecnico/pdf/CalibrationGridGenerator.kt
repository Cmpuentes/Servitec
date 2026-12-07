package com.gesnnova.serviciotecnico.pdf

import android.content.Context
import com.tom_roush.pdfbox.pdmodel.PDDocument
import com.tom_roush.pdfbox.pdmodel.PDPage
import com.tom_roush.pdfbox.pdmodel.PDPageContentStream
import com.tom_roush.pdfbox.pdmodel.font.PDType1Font
import com.tom_roush.pdfbox.pdmodel.graphics.state.PDExtendedGraphicsState
import java.io.File

/**
 * Genera una copia de la plantilla con una cuadrícula encima para medir
 * las coordenadas de cada campo.
 *
 * Recordatorios sobre el sistema de coordenadas de PDF:
 *  - La unidad es el punto (1/72 de pulgada).
 *  - El origen (0,0) está en la esquina INFERIOR izquierda: Y crece hacia arriba.
 *
 * Líneas azules tenues: cada 10 pt. Líneas rojas con número: cada 50 pt.
 */

object CalibrationGridGenerator{

    private const val PLANTILLA = "plantilla_formatos.pdf"
    private const val PASO_MENOR = 10
    private const val PASO_MAYOR = 50

    fun generar(context: Context): File {
        val salida = File(context.filesDir, "calibracion/cuadricula.pdf")
        salida.parentFile?.mkdirs()

        context.assets.open(PLANTILLA).use { entrada ->
            PDDocument.load(entrada).use {documento ->
                documento.pages.forEachIndexed { indice, pagina ->
                    dibujarCuadricula(documento, pagina, indice + 1)
                }
                documento.save(salida)
            }
        }
        return salida
    }

    private fun dibujarCuadricula(documento: PDDocument, pagina: PDPage, numero: Int){
        //Se usa el cropBox (área visible). Si su esquina no es (0,0), las
        //coordenadas se desplazan; por eso se suma x0/y0 en todo el dibujo.
        val caja = pagina.cropBox
        val x0 = caja.lowerLeftX
        val y0 = caja.lowerLeftY
        val ancho = caja.width
        val alto = caja.height

        val tenue = PDExtendedGraphicsState().apply { setStrokingAlphaConstant(0.25f) }
        val fuerte = PDExtendedGraphicsState().apply {
            setStrokingAlphaConstant(0.6f)
            setNonStrokingAlphaConstant(0.9f)
        }

        // APPEND: dibuja encima del contenido existente.
        // El último 'true' (resetContext) aísla nuestro dibujo de cualquier
        // transformación que haya dejado la plantilla.
        PDPageContentStream(documento, pagina, PDPageContentStream.AppendMode.APPEND, true, true).use { cs ->
            //Líneas cada 10 pt (se omiten las que caen en múltiplos de 50)
            cs.setGraphicsStateParameters(tenue)
            cs.setStrokingColor(0f, 0.4f, 1f)
            cs.setLineWidth(0.25f)
            trazarLineas(cs, x0, y0, ancho, alto, PASO_MENOR, omitirMayores = false)
            cs.stroke()

            //Lineas cada 50 pt.
            cs.setGraphicsStateParameters(fuerte)
            cs.setStrokingColor(0.9f, 0.1f, 0.1f)
            cs.setLineWidth(0.6f)
            trazarLineas(cs, x0, y0, ancho, alto, PASO_MAYOR, omitirMayores = false)
            cs.stroke()

            // Números en los cuatro bordes para leer la cuadrícula desde cualquier zona.
            cs.setNonStrokingColor(0.9f, 0.1f, 0.1f)
            for (x in 0..ancho.toInt() step PASO_MAYOR){
                texto(cs, x0 + x + 1, y0 + 2, "$x", 6f)
                texto(cs, x0 + x + 1, y0 + alto - 8, "$x", 6f)
            }
            for (y in 0..alto.toInt() step PASO_MAYOR) {
                texto(cs, x0 + 2, y0 + y + 1, "$y", 6f)
                texto(cs, x0 + ancho - 14, y0 + y + 1, "$y", 6f)
            }

            // Datos de la página: tamaño y rotación.
            // Si la rotación no es 0, avísame: cambia cómo se escriben las coordenadas.
            texto(
                cs, x0 + ancho / 2 - 70, y0 + 12,
                "Pagina $numero - ${ancho.toInt()} x ${alto.toInt()} pt - rotacion ${pagina.rotation}",
                7f
            )
        }
    }

    private fun trazarLineas(
        cs: PDPageContentStream,
        x0: Float, y0: Float, ancho: Float, alto: Float,
        paso: Int, omitirMayores: Boolean
    ) {
        for (x in 0..ancho.toInt() step paso) {
            if (omitirMayores && x % PASO_MAYOR == 0) continue
            cs.moveTo(x0 + x, y0)
            cs.lineTo(x0 + x, y0 + alto)
        }
        for (y in 0..alto.toInt() step paso) {
            if (omitirMayores && y % PASO_MAYOR == 0) continue
            cs.moveTo(x0, y0 + y)
            cs.lineTo(x0 + ancho, y0 + y)
        }
    }

    // Helvetica basta aquí: solo números y texto sin tildes.
    // Para los datos reales usaremos una fuente TTF incrustada.
    private fun texto(cs: PDPageContentStream, x: Float, y: Float, valor: String, tamano: Float) {
        cs.beginText()
        cs.setFont(PDType1Font.HELVETICA_BOLD, tamano)
        cs.newLineAtOffset(x, y)
        cs.showText(valor)
        cs.endText()
    }
}
