package com.gesnnova.serviciotecnico.pdf

import android.graphics.BitmapFactory
import com.gesnnova.serviciotecnico.pdf.coordenadas.Caja
import com.tom_roush.pdfbox.pdmodel.PDDocument
import com.tom_roush.pdfbox.pdmodel.PDPageContentStream
import com.tom_roush.pdfbox.pdmodel.graphics.image.LosslessFactory
import com.tom_roush.pdfbox.pdmodel.graphics.image.PDImageXObject
import java.io.File

fun estamparImagen(
    contentStream: PDPageContentStream,
    caja: Caja,
    imagen: PDImageXObject?
) {

    if (imagen == null) return

    val escala = minOf(
        caja.ancho / imagen.width,
        caja.alto / imagen.height
    )

    val ancho = imagen.width * escala
    val alto = imagen.height * escala

    val x = caja.x + (caja.ancho - ancho) / 2

    val y = caja.y

    contentStream.drawImage(
        imagen,
        x,
        y,
        ancho,
        alto
    )

}

fun cargarFirma(
    documento: PDDocument,
    archivo: File?
): PDImageXObject? {

    return archivo
        ?.takeIf { it.exists() }
        ?.let {

            val bitmap = BitmapFactory.decodeFile(it.path) ?: return null

            LosslessFactory.createFromImage(
                documento,
                bitmap
            )

        }
}