package com.gesnnova.serviciotecnico.data.local

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.media.ExifInterface
import android.net.Uri
import java.io.File
import kotlin.math.max
import kotlin.math.roundToInt

private const val LADO_MAXIMO = 1600
private const val CALIDAD_JPEG = 80

/**
 * Prepara una foto para el reporte:
 * 1. La carga reducida (una foto de 12 MP no cabe cómoda en memoria).
 * 2. La gira según su dato EXIF, para que no salga acostada en el PDF.
 * 3. La deja con su lado mayor en 1600 px y la guarda como JPEG al 80 %.
 * Devuelve false si no se pudo leer la imagen.
 */
fun prepararFoto(context: Context, origen: Uri, destino: File): Boolean {
    val resolver = context.contentResolver

    // 1. Dimensiones y reducción en potencias de 2
    val dimensiones = BitmapFactory.Options().apply { inJustDecodeBounds = true }
    resolver.openInputStream(origen)?.use { BitmapFactory.decodeStream(it, null, dimensiones) }
    val ladoMayor = max(dimensiones.outWidth, dimensiones.outHeight)
    if (ladoMayor <= 0) return false
    var reduccion = 1
    while (ladoMayor / (reduccion * 2) >= LADO_MAXIMO) reduccion *= 2

    val cargada = resolver.openInputStream(origen)?.use {
        BitmapFactory.decodeStream(it, null, BitmapFactory.Options().apply { inSampleSize = reduccion })
    } ?: return false

    // 2. Orientación EXIF: el teléfono a veces guarda la foto "acostada" con una nota de cuánto girarla
    val grados = resolver.openInputStream(origen)?.use { entrada ->
        when (ExifInterface(entrada).getAttributeInt(ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_NORMAL)) {
            ExifInterface.ORIENTATION_ROTATE_90 -> 90f
            ExifInterface.ORIENTATION_ROTATE_180 -> 180f
            ExifInterface.ORIENTATION_ROTATE_270 -> 270f
            else -> 0f
        }
    } ?: 0f

    // 3. Girar y ajustar al tamaño final en una sola operación
    val escala = minOf(1f, LADO_MAXIMO.toFloat() / max(cargada.width, cargada.height))
    val matriz = Matrix().apply {
        postRotate(grados)
        postScale(escala, escala)
    }
    val final = Bitmap.createBitmap(cargada, 0, 0, cargada.width, cargada.height, matriz, true)

    destino.parentFile?.mkdirs()
    destino.outputStream().use { final.compress(Bitmap.CompressFormat.JPEG, CALIDAD_JPEG, it) }
    if (final !== cargada) cargada.recycle()
    final.recycle()
    return true
}

/** Tamaño reducido para miniaturas en pantalla. */
fun cargarMiniatura(ruta: String, ladoMaximo: Int = 300): Bitmap? {
    val dimensiones = BitmapFactory.Options().apply { inJustDecodeBounds = true }
    BitmapFactory.decodeFile(ruta, dimensiones)
    val ladoMayor = max(dimensiones.outWidth, dimensiones.outHeight)
    if (ladoMayor <= 0) return null
    val reduccion = (ladoMayor.toFloat() / ladoMaximo).roundToInt().coerceAtLeast(1)
    return BitmapFactory.decodeFile(ruta, BitmapFactory.Options().apply { inSampleSize = reduccion })
}
