package com.gesnnova.serviciotecnico.data.local

import android.graphics.Bitmap
import java.io.File

/** Guarda la imagen como PNG (conserva la transparencia). */
fun Bitmap.guardarComoPng(destino: File) {
    destino.parentFile?.mkdirs()
    destino.outputStream().use { salida -> compress(Bitmap.CompressFormat.PNG, 100, salida) }
}
