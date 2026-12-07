package com.gesnnova.serviciotecnico.pdf

import com.gesnnova.serviciotecnico.pdf.coordenadas.Caja
import com.tom_roush.pdfbox.pdmodel.PDPageContentStream
import com.tom_roush.pdfbox.pdmodel.font.PDFont

// Margen interno de cada caja, en puntos.
private const val MARGEN_X = 2f
private const val MARGEN_Y = 3f

// Proporción aproximada de la altura de las mayúsculas respecto al tamaño de la fuente.
private const val FACTOR_MAYUSCULAS = 0.7f

// Tamaños que se prueban, de mayor a menor, cuando el texto no cabe.
private val TAMANOS = listOf(9f, 8.5f, 8f, 7.5f, 7f, 6.5f)

private const val TEXTO_ANEXO = "Ver anexo"

/**
 * Escribe un texto dentro de una caja.
 * - Caja de un renglón: el texto se centra verticalmente y se reduce si es muy ancho.
 * - Caja de varios renglones: el texto se reparte apoyado sobre los renglones.
 *
 * Devuelve true si el texto cupo y false si fue al anexo.
 */
fun escribirTexto(
    contentStream: PDPageContentStream,
    caja: Caja,
    texto: String,
    fuente: PDFont,
    tamano: Float = TAMANOS.first()
): Boolean {
    if (caja.renglones > 1) {
        return escribirTextoMultilinea(contentStream, caja, texto, fuente)
    }

    val limpio = texto.trim()
    val anchoDisponible = caja.ancho - MARGEN_X * 2

    // Primer tamaño (desde el pedido hacia abajo) con el que el texto cabe a lo ancho.
    // Si ninguno sirve, se usa el más pequeño: en una sola línea no hay anexo.
    val tamanoFinal = TAMANOS
        .filter { it <= tamano }
        .firstOrNull { anchoDe(limpio, fuente, it) <= anchoDisponible }
        ?: TAMANOS.last()

    val x = caja.x + MARGEN_X
    val y = caja.y + (caja.alto - tamanoFinal * FACTOR_MAYUSCULAS) / 2
    escribirLinea(contentStream, x, y, limpio, fuente, tamanoFinal)
    return true
}

/**
 * Escribe un texto en una caja de varios renglones.
 * Reduce el tamaño hasta que quepa; si no cabe ni con el mínimo,
 * escribe "Ver anexo" en el primer renglón y devuelve false.
 */
fun escribirTextoMultilinea(
    contentStream: PDPageContentStream,
    caja: Caja,
    texto: String,
    fuente: PDFont
): Boolean {
    val anchoDisponible = caja.ancho - MARGEN_X * 2

    for (tamano in TAMANOS) {
        val lineas = dividirEnLineas(texto, fuente, tamano, anchoDisponible)
        if (lineas.size <= caja.renglones) {
            lineas.forEachIndexed { indice, linea ->
                escribirEnRenglon(contentStream, caja, indice, linea, fuente, tamano)
            }
            return true
        }
    }

    // Se escribe directamente, sin pasar por escribirTexto, para evitar llamadas circulares.
    escribirEnRenglon(contentStream, caja, 0, TEXTO_ANEXO, fuente, TAMANOS.first())
    return false
}

/**
 * Parte un texto en líneas que quepan en el ancho dado.
 * Respeta los saltos de línea que escribió el usuario: cada párrafo empieza en línea nueva.
 * Limitación conocida: una sola palabra más ancha que la caja queda en su propia línea y se sale.
 */
fun dividirEnLineas(
    texto: String,
    fuente: PDFont,
    tamano: Float,
    anchoMaximo: Float
): List<String> {
    val lineas = mutableListOf<String>()

    val parrafos = texto.trim().split("\n").filter { it.isNotBlank() }

    for (parrafo in parrafos) {
        val palabras = parrafo.trim().split(Regex("\\s+"))
        var lineaActual = ""

        for (palabra in palabras) {
            val prueba = if (lineaActual.isEmpty()) palabra else "$lineaActual $palabra"

            if (anchoDe(prueba, fuente, tamano) <= anchoMaximo) {
                lineaActual = prueba
            } else {
                if (lineaActual.isNotEmpty()) lineas.add(lineaActual)
                lineaActual = palabra
            }
        }

        if (lineaActual.isNotEmpty()) lineas.add(lineaActual)
    }

    return lineas
}

/** Escribe una línea apoyada sobre el renglón [indice] de la caja, contando desde arriba. */
private fun escribirEnRenglon(
    contentStream: PDPageContentStream,
    caja: Caja,
    indice: Int,
    texto: String,
    fuente: PDFont,
    tamano: Float
) {
    val alturaRenglon = caja.alto / caja.renglones
    val x = caja.x + MARGEN_X
    val y = caja.y + caja.alto - (indice + 1) * alturaRenglon + MARGEN_Y
    escribirLinea(contentStream, x, y, texto, fuente, tamano)
}

/** Los cinco pasos de PdfBox para escribir una línea de texto en (x, y). */
 fun escribirLinea(
    contentStream: PDPageContentStream,
    x: Float,
    y: Float,
    texto: String,
    fuente: PDFont,
    tamano: Float
) {
    contentStream.beginText()
    contentStream.setFont(fuente, tamano)
    contentStream.newLineAtOffset(x, y)
    contentStream.showText(texto)
    contentStream.endText()
}

/** Ancho que ocupa un texto, en puntos. Las fuentes miden en milésimas del tamaño. */
private fun anchoDe(texto: String, fuente: PDFont, tamano: Float): Float =
    fuente.getStringWidth(texto) / 1000 * tamano