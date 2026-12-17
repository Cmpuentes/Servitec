package com.gesnnova.serviciotecnico.ui.componentes.firma

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Draw
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import com.canhub.cropper.CropImageContract
import com.canhub.cropper.CropImageContractOptions
import com.canhub.cropper.CropImageOptions
import com.canhub.cropper.CropImageView
import com.gesnnova.serviciotecnico.modelo.OrigenFirma

/**
 * Muestra una firma o, si no hay, las opciones para firmar:
 * - Dibujar con el dedo (la principal).
 * - Desde una foto o la galería: recortar y quitar el fondo del papel.
 *
 * No sabe dónde se guarda la firma: entrega el Bitmap y su origen con onFirmar.
 * Se usa para las cuatro firmas del cliente y para la del técnico.
 */
@Composable
fun CampoFirma(
    titulo: String,
    ruta: String?,
    onFirmar: (Bitmap, OrigenFirma) -> Unit,
    onBorrar: () -> Unit,
    modifier: Modifier = Modifier
) {
    var mostrarLienzo by rememberSaveable { mutableStateOf(false) }
    var confirmarBorrado by rememberSaveable { mutableStateOf(false) }
    // Imagen ya recortada, pendiente de quitarle el fondo. Uri es Parcelable,
    // así que sobrevive aunque Android cierre la app mientras está en la cámara.
    var imagenRecortada by rememberSaveable { mutableStateOf<Uri?>(null) }

    // Abre la pantalla de la librería: elegir cámara o galería y recortar
    val recortador = rememberLauncherForActivityResult(CropImageContract()) { resultado ->
        if (resultado.isSuccessful) imagenRecortada = resultado.uriContent
    }
    val abrirRecortador = {
        recortador.launch(
            CropImageContractOptions(
                uri = null,   // null = la librería pregunta si usar la cámara o la galería
                cropImageOptions = CropImageOptions(
                    imageSourceIncludeCamera = true,
                    imageSourceIncludeGallery = true,
                    guidelines = CropImageView.Guidelines.ON,
                    activityTitle = "Recorta la firma",
                    cropMenuCropButtonTitle = "Listo"
                )
            )
        )
    }

    // La ruta cambia con cada firma nueva, así que la imagen se vuelve a leer solo cuando hace falta
    val imagen = remember(ruta) { ruta?.let { BitmapFactory.decodeFile(it)?.asImageBitmap() } }
    val colorScheme = MaterialTheme.colorScheme

    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(titulo, style = MaterialTheme.typography.bodyMedium)

        if (imagen == null) {
            OutlinedButton(
                onClick = { mostrarLienzo = true },
                modifier = Modifier.fillMaxWidth().height(100.dp),
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(Icons.Default.Draw, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text("Toca para firmar")
            }
            TextButton(onClick = abrirRecortador, modifier = Modifier.fillMaxWidth()) {
                Icon(Icons.Default.PhotoCamera, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text("Usar una foto de la firma")
            }
        } else {
            // Fondo blanco, como el papel del formato
            Surface(
                modifier = Modifier.fillMaxWidth().height(120.dp),
                shape = RoundedCornerShape(12.dp),
                color = Color.White,
                border = BorderStroke(1.dp, colorScheme.outline)
            ) {
                Image(
                    bitmap = imagen,
                    contentDescription = titulo,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.fillMaxSize().padding(8.dp)
                )
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                TextButton(onClick = { confirmarBorrado = true }) {
                    Text("Borrar", color = colorScheme.error)
                }
                TextButton(onClick = abrirRecortador) { Text("Desde foto") }
                TextButton(onClick = { mostrarLienzo = true }) { Text("Volver a firmar") }
            }
        }
    }

    if (mostrarLienzo) {
        LienzoFirma(
            titulo = titulo,
            onAceptar = { bitmap ->
                onFirmar(bitmap, OrigenFirma.DIBUJO)
                mostrarLienzo = false
            },
            onCancelar = { mostrarLienzo = false }
        )
    }

    imagenRecortada?.let { uri ->
        AjustarFirmaImagen(
            uri = uri,
            onAceptar = { bitmap ->
                onFirmar(bitmap, OrigenFirma.IMAGEN)
                imagenRecortada = null
            },
            onCancelar = { imagenRecortada = null }
        )
    }

    if (confirmarBorrado) {
        AlertDialog(
            onDismissRequest = { confirmarBorrado = false },
            title = { Text("¿Borrar la firma?") },
            text = { Text("Habrá que firmar de nuevo.") },
            confirmButton = {
                TextButton(onClick = {
                    onBorrar()
                    confirmarBorrado = false
                }) { Text("Borrar", color = colorScheme.error) }
            },
            dismissButton = {
                TextButton(onClick = { confirmarBorrado = false }) { Text("Cancelar") }
            }
        )
    }
}
