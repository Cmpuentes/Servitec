package com.gesnnova.serviciotecnico.pdf

import com.gesnnova.serviciotecnico.pdf.coordenadas.Caja
import com.tom_roush.pdfbox.pdmodel.PDPageContentStream

fun encerrarEnCirculo(contentStream: PDPageContentStream, caja: Caja) {
    val cx = caja.x + caja.ancho / 2
    val cy = caja.y + caja.alto / 2
    val r = maxOf(caja.ancho, caja.alto) / 2 + 1.5f   // un poco más grande que el número
    val k = 0.5523f * r                               // distancia de los puntos de control

    contentStream.setStrokingColor(0f, 0f, 0f)
    contentStream.setLineWidth(0.8f)
    contentStream.moveTo(cx + r, cy)
    contentStream.curveTo(cx + r, cy + k, cx + k, cy + r, cx, cy + r)
    contentStream.curveTo(cx - k, cy + r, cx - r, cy + k, cx - r, cy)
    contentStream.curveTo(cx - r, cy - k, cx - k, cy - r, cx, cy - r)
    contentStream.curveTo(cx + k, cy - r, cx + r, cy - k, cx + r, cy)
    contentStream.stroke()
}

fun marcarX(
    contentStream: PDPageContentStream,
    caja: Caja
) {

    // Centro de la caja
    val cx = caja.x + caja.ancho / 2
    val cy = caja.y + caja.alto / 2

    // Usamos el lado menor para que la X conserve proporción
    val lado = minOf(caja.ancho, caja.alto)

    // Tamaño desde el centro hacia cada extremo
    val m = lado * 0.7f / 2

    contentStream.setStrokingColor(0f, 0f, 0f)
    contentStream.setLineWidth(1f)

    // Primera diagonal: abajo izquierda -> arriba derecha
    contentStream.moveTo(
        cx - m,
        cy - m
    )

    contentStream.lineTo(
        cx + m,
        cy + m
    )

    // Segunda diagonal: arriba izquierda -> abajo derecha
    contentStream.moveTo(
        cx - m,
        cy + m
    )

    contentStream.lineTo(
        cx + m,
        cy - m
    )

    // Dibuja ambas líneas
    contentStream.stroke()
}

fun marcarSiNo(
    contentStream: PDPageContentStream,
    valor: Boolean?,
    cajaSi: Caja,
    cajaNo: Caja
){

    when (valor){
        true -> marcarX(contentStream, cajaSi)
        false -> marcarX(contentStream, cajaNo)
        null -> {}
    }
}

fun marcarCalificacion(
    contentStream: PDPageContentStream,
    valor: Int?,
    cajas: List<Caja>
){

    if (valor == null || valor !in 1..5) return

    if (valor !in 1..5) return

    encerrarEnCirculo(
        contentStream,
        cajas[valor - 1]
    )
}