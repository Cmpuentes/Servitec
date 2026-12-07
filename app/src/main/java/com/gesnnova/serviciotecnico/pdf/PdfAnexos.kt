package com.gesnnova.serviciotecnico.pdf

import com.gesnnova.serviciotecnico.pdf.coordenadas.Caja
import com.tom_roush.pdfbox.pdmodel.PDDocument
import com.tom_roush.pdfbox.pdmodel.PDPage
import com.tom_roush.pdfbox.pdmodel.PDPageContentStream
import com.tom_roush.pdfbox.pdmodel.common.PDRectangle
import com.tom_roush.pdfbox.pdmodel.font.PDFont
import com.tom_roush.pdfbox.pdmodel.graphics.image.PDImageXObject

data class EntradaAnexo(val titulo: String, val texto: String)

data class LineaAnexo(val texto: String, val tamano: Float)

data class FotoAnexo(val imagen: PDImageXObject, val leyenda: String)

private const val MARGEN = 50f
private const val INTERLINEADO = 12f
private const val TAMANO_TITULO = 10.5f
private const val TAMANO_TEXTO = 9f

fun agregarAnexoTextos(
    documento: PDDocument,
    fuente: PDFont,
    numeroCaso: String,
    entradas: List<EntradaAnexo>
) {

    if (entradas.isEmpty()) return

    val lineas = mutableListOf<LineaAnexo>()

    val anchoUtil = PDRectangle.LETTER.width - (MARGEN * 2)

    entradas.forEach { entrada ->

        // Título
        lineas.add(
            LineaAnexo(
                entrada.titulo,
                TAMANO_TITULO
            )
        )

        // Texto dividido
        dividirEnLineas(
            texto = entrada.texto,
            fuente = fuente,
            tamano = TAMANO_TEXTO,
            anchoMaximo = anchoUtil
        ).forEach {

            lineas.add(
                LineaAnexo(
                    it,
                    TAMANO_TEXTO
                )
            )
        }

        // Separación
        lineas.add(
            LineaAnexo(
                "",
                TAMANO_TEXTO
            )
        )
    }

    val yInicio = PDRectangle.LETTER.height - MARGEN

    val lineasPorPagina =
        ((yInicio - MARGEN) / INTERLINEADO).toInt() - 2

    lineas
        .chunked(lineasPorPagina)
        .forEach { grupo ->

            val pagina = PDPage(PDRectangle.LETTER)

            documento.addPage(pagina)

            PDPageContentStream(
                documento,
                pagina
            ).use { cs ->

                escribirLinea(
                    contentStream = cs,
                    texto = "ANEXO - Caso $numeroCaso",
                    fuente = fuente,
                    tamano = 12f,
                    x = MARGEN,
                    y = yInicio
                )

                grupo.forEachIndexed { indice, linea ->

                    escribirLinea(
                        contentStream = cs,
                        texto = linea.texto,
                        fuente = fuente,
                        tamano = linea.tamano,
                        x = MARGEN,
                        y = yInicio - 25f - indice * INTERLINEADO
                    )

                }

            }

        }
}

fun agregarAnexoFotos(
    documento: PDDocument,
    fuente: PDFont,
    numeroCaso: String,
    fotos: List<FotoAnexo>
) {

    if (fotos.isEmpty()) return

    val margen = 50f
    val espacio = 15f
    val encabezado = 25f

    val anchoUtil = PDRectangle.LETTER.width - margen * 2
    val altoUtil = PDRectangle.LETTER.height - margen * 2 - encabezado

    val anchoCelda = (anchoUtil - espacio) / 2
    val altoCelda = (altoUtil - espacio) / 2

    fotos.chunked(4).forEach { grupo ->

        val pagina = PDPage(PDRectangle.LETTER)
        documento.addPage(pagina)

        PDPageContentStream(documento, pagina).use { cs ->

            escribirLinea(
                contentStream = cs,
                texto = "ANEXO FOTOGRÁFICO - Caso $numeroCaso",
                fuente = fuente,
                tamano = 12f,
                x = margen,
                y = PDRectangle.LETTER.height - margen
            )

            grupo.forEachIndexed { indice, foto ->

                val columna = indice % 2
                val fila = indice / 2

                val x = margen + columna * (anchoCelda + espacio)

                val y =
                    PDRectangle.LETTER.height -
                            margen -
                            encabezado -
                            (fila + 1) * altoCelda -
                            fila * espacio

                val altoLeyenda = 15f

                val cajaFoto = Caja(
                    x = x,
                    y = y + altoLeyenda,
                    ancho = anchoCelda,
                    alto = altoCelda - altoLeyenda
                )

                val cajaLeyenda = Caja(
                    x = x,
                    y = y,
                    ancho = anchoCelda,
                    alto = altoLeyenda,
                    renglones = 1
                )

                estamparImagen(
                    contentStream = cs,
                    caja = cajaFoto,
                    imagen = foto.imagen
                )

                escribirTexto(
                    contentStream = cs,
                    caja = cajaLeyenda,
                    texto = foto.leyenda,
                    fuente = fuente
                )
            }

        }

    }
}