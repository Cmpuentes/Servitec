package com.gesnnova.serviciotecnico.ui.componentes.firma

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Color
import android.net.Uri
import kotlin.math.max

/**
 * Lee una imagen desde un Uri reduciéndola para que su lado mayor no pase de [ladoMaximo].
 * Una foto de 12 MP ocupa unos 48 MB en memoria; reducida a 1200 px, menos de 2 MB.
 */
fun cargarImagenReducida(context: Context, uri: Uri, ladoMaximo: Int = 1200): Bitmap? {
    // 1. Leer solo las dimensiones, sin cargar la imagen
    val dimensiones = BitmapFactory.Options().apply { inJustDecodeBounds = true }
    context.contentResolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, dimensiones) }
    val ladoMayor = max(dimensiones.outWidth, dimensiones.outHeight)
    if (ladoMayor <= 0) return null

    // 2. Calcular cuánto reducir (siempre en potencias de 2) y cargar
    var reduccion = 1
    while (ladoMayor / (reduccion * 2) >= ladoMaximo) reduccion *= 2
    val opciones = BitmapFactory.Options().apply { inSampleSize = reduccion }
    return context.contentResolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, opciones) }
}

/**
 * Convierte la foto de una firma en papel en una firma con fondo transparente,
 * recortada al borde del trazo.
 *
 * - Calcula qué tan claro es el papel (el 80 % de la imagen suele ser papel).
 * - Cada píxel se vuelve más transparente cuanto más se parece al papel.
 * - [sensibilidad] (10 a 150): cuánto más oscuro que el papel debe ser un píxel
 *   para contar como tinta. Más alto = quita más sombras, pero puede borrar trazos suaves.
 *
 * Devuelve null si no encontró ningún trazo.
 */
fun quitarFondoFirma(original: Bitmap, sensibilidad: Float): Bitmap? {
    val ancho = original.width
    val alto = original.height
    val pixeles = IntArray(ancho * alto)
    original.getPixels(pixeles, 0, ancho, 0, 0, ancho, alto)

    // Brillo de cada píxel (0 = negro, 255 = blanco)
    val brillo = IntArray(pixeles.size) { i ->
        val c = pixeles[i]
        (0.299f * Color.red(c) + 0.587f * Color.green(c) + 0.114f * Color.blue(c)).toInt()
    }

    // Brillo del papel: el valor por debajo del cual está el 80 % de los píxeles
    val histograma = IntArray(256)
    brillo.forEach { histograma[it.coerceIn(0, 255)]++ }
    var acumulado = 0
    var papel = 255
    for (nivel in 0..255) {
        acumulado += histograma[nivel]
        if (acumulado >= pixeles.size * 0.8f) { papel = nivel; break }
    }

    val transicion = 40f   // suaviza el borde del trazo para que no se vea pixelado
    var izquierda = ancho; var derecha = -1; var arriba = alto; var abajo = -1

    for (i in pixeles.indices) {
        val diferencia = papel - brillo[i] - sensibilidad
        val opacidad = (diferencia / transicion).coerceIn(0f, 1f)
        val alfa = (opacidad * 255).toInt()
        val c = pixeles[i]
        // Se conserva el color de la tinta (azul o negra) y se cambia solo la transparencia
        pixeles[i] = Color.argb(alfa, Color.red(c), Color.green(c), Color.blue(c))

        if (alfa > 25) {
            val x = i % ancho
            val y = i / ancho
            if (x < izquierda) izquierda = x
            if (x > derecha) derecha = x
            if (y < arriba) arriba = y
            if (y > abajo) abajo = y
        }
    }
    if (derecha < 0) return null   // no hay tinta

    val sinFondo = Bitmap.createBitmap(pixeles, ancho, alto, Bitmap.Config.ARGB_8888)

    // Recorte al borde del trazo con un pequeño margen
    val margen = 6
    val x0 = (izquierda - margen).coerceAtLeast(0)
    val y0 = (arriba - margen).coerceAtLeast(0)
    val x1 = (derecha + margen).coerceAtMost(ancho - 1)
    val y1 = (abajo + margen).coerceAtMost(alto - 1)
    return Bitmap.createBitmap(sinFondo, x0, y0, x1 - x0 + 1, y1 - y0 + 1)
}
