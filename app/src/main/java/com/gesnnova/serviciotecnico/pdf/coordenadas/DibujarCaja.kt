package com.gesnnova.serviciotecnico.pdf.coordenadas

import com.tom_roush.pdfbox.pdmodel.PDPageContentStream

fun dibujarCaja(
    contentStream: PDPageContentStream,
    caja: Caja
){
    contentStream.addRect(
        caja.x,
        caja.y,
        caja.ancho,
        caja.alto
    )
    contentStream.stroke()
}



