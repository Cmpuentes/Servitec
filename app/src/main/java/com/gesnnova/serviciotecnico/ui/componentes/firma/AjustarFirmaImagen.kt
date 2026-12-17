package com.gesnnova.serviciotecnico.ui.componentes.firma

import android.graphics.Bitmap
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext

/**
 * Segundo paso de la firma desde imagen: quitar el fondo del papel.
 * Muestra el resultado y un control de sensibilidad para fotos con sombra.
 */
@Composable
fun AjustarFirmaImagen(
    uri: Uri,
    onAceptar: (Bitmap) -> Unit,
    onCancelar: () -> Unit
) {
    val context = LocalContext.current
    var sensibilidad by rememberSaveable { mutableStateOf(40f) }
    var original by remember { mutableStateOf<Bitmap?>(null) }
    var resultado by remember { mutableStateOf<Bitmap?>(null) }
    var procesando by remember { mutableStateOf(true) }

    // Cargar la imagen una sola vez, fuera del hilo principal
    LaunchedEffect(uri) {
        original = withContext(Dispatchers.IO) { cargarImagenReducida(context, uri) }
    }

    // Recalcular cuando cambia la sensibilidad. Si el control se sigue moviendo,
    // este bloque se cancela y empieza de nuevo: solo se procesa el valor final.
    LaunchedEffect(original, sensibilidad) {
        val imagen = original ?: return@LaunchedEffect
        procesando = true
        delay(150)
        resultado = withContext(Dispatchers.Default) { quitarFondoFirma(imagen, sensibilidad) }
        procesando = false
    }

    Dialog(onDismissRequest = onCancelar, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Surface(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            shape = RoundedCornerShape(24.dp),
            color = MaterialTheme.colorScheme.surface
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text("Ajustar firma", style = MaterialTheme.typography.titleLarge)

                // Vista previa sobre papel blanco, como quedará en el PDF
                Surface(
                    modifier = Modifier.fillMaxWidth().height(180.dp),
                    shape = RoundedCornerShape(12.dp),
                    color = Color.White,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        val imagen = resultado
                        when {
                            imagen != null -> Image(
                                bitmap = imagen.asImageBitmap(),
                                contentDescription = "Vista previa de la firma",
                                contentScale = ContentScale.Fit,
                                modifier = Modifier.fillMaxSize().padding(8.dp)
                            )
                            !procesando -> Text(
                                "No se detectó la firma.\nBaja la sensibilidad.",
                                color = Color.Gray,
                                textAlign = TextAlign.Center
                            )
                        }
                        if (procesando) CircularProgressIndicator()
                    }
                }

                Text("Sensibilidad", style = MaterialTheme.typography.bodyMedium)
                Slider(
                    value = sensibilidad,
                    onValueChange = { sensibilidad = it },
                    valueRange = 10f..150f
                )
                Text(
                    "Si se ven sombras o manchas, súbela. Si el trazo se ve cortado, bájala.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.End)
                ) {
                    TextButton(onClick = onCancelar) { Text("Cancelar") }
                    Button(
                        onClick = { resultado?.let(onAceptar) },
                        enabled = resultado != null && !procesando
                    ) { Text("Usar firma") }
                }
            }
        }
    }
}
