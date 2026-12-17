package com.gesnnova.serviciotecnico.ui.servicio.pasos

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.PhotoSizeSelectActual
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import androidx.core.content.FileProvider
import com.gesnnova.serviciotecnico.data.local.FotoEntity
import com.gesnnova.serviciotecnico.data.local.cargarMiniatura
import com.gesnnova.serviciotecnico.ui.componentes.CampoTexto
import com.gesnnova.serviciotecnico.ui.componentes.TarjetaSeccion
import com.gesnnova.serviciotecnico.ui.servicio.AccionesFotos
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@Composable
fun PasoFotos(acciones: AccionesFotos) {
    val context = LocalContext.current

    // ---------- Cámara ----------
    // La cámara necesita saber dónde guardar la foto ANTES de abrirse.
    // Ese Uri se guarda con rememberSaveable por si Android cierra la app mientras la cámara está abierta.
    var uriCamara by rememberSaveable { mutableStateOf<Uri?>(null) }
    val camara = rememberLauncherForActivityResult(ActivityResultContracts.TakePicture()) { exito ->
        val uri = uriCamara
        if (exito && uri != null) acciones.onAgregar(listOf(uri))
        uriCamara = null
    }
    val abrirCamara = {
        val archivo = acciones.archivoParaCamara()
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", archivo)
        uriCamara = uri
        camara.launch(uri)
    }

    // ---------- Galería (selector de fotos de Android, varias a la vez) ----------
    val galeria = rememberLauncherForActivityResult(ActivityResultContracts.PickMultipleVisualMedia(maxItems = 20)) { uris ->
        acciones.onAgregar(uris)
    }

    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {

        TarjetaSeccion(
            titulo = "Evidencias",
            icono = Icons.Default.PhotoSizeSelectActual,
            descripcion = "Toma todas las fotos que consideres. Se imprimen en el anexo en este orden."
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Button(onClick = abrirCamara, modifier = Modifier.weight(1f)) {
                    Icon(Icons.Default.PhotoCamera, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("Cámara")
                }
                OutlinedButton(
                    onClick = {
                        galeria.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                    },
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Default.PhotoLibrary, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("Galería")
                }
            }

            if (acciones.procesando > 0) {
                Text(
                    "Preparando ${acciones.procesando} foto(s)…",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
            }

            Text(
                text = when (acciones.fotos.size) {
                    0 -> "Aún no hay fotos."
                    1 -> "1 foto en el anexo."
                    else -> "${acciones.fotos.size} fotos en el anexo."
                },
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        acciones.fotos.forEachIndexed { indice, foto ->
            // key: si las fotos cambian de orden, cada tarjeta conserva su propio estado
            androidx.compose.runtime.key(foto.id) {
                TarjetaFoto(
                    foto = foto,
                    numero = indice + 1,
                    esPrimera = indice == 0,
                    esUltima = indice == acciones.fotos.lastIndex,
                    acciones = acciones
                )
            }
        }
    }
}

@Composable
private fun TarjetaFoto(
    foto: FotoEntity,
    numero: Int,
    esPrimera: Boolean,
    esUltima: Boolean,
    acciones: AccionesFotos
) {
    var confirmarBorrado by rememberSaveable { mutableStateOf(false) }
    // Leyenda en estado local, como el firmante: el campo no espera la ida y vuelta a Room
    var leyenda by rememberSaveable(foto.id) { mutableStateOf(foto.leyenda) }

    // La miniatura se carga fuera del hilo principal; mientras tanto se ve un recuadro gris
    val miniatura by produceState<ImageBitmap?>(initialValue = null, foto.ruta) {
        value = withContext(Dispatchers.IO) { cargarMiniatura(foto.ruta)?.asImageBitmap() }
    }

    TarjetaSeccion(titulo = "Foto $numero") {
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Box(
                modifier = Modifier
                    .size(96.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant),
                contentAlignment = Alignment.Center
            ) {
                miniatura?.let {
                    Image(
                        bitmap = it,
                        contentDescription = "Foto $numero",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.size(96.dp)
                    )
                }
            }
            Column(modifier = Modifier.weight(1f)) {
                CampoTexto(
                    valor = leyenda,
                    onCambio = {
                        leyenda = it
                        acciones.onLeyenda(foto.id, it.trim())
                    },
                    etiqueta = "Leyenda (opcional)",
                    mayusculas = KeyboardCapitalization.Sentences
                )
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    IconButton(onClick = { acciones.onMover(foto.id, -1) }, enabled = !esPrimera) {
                        Icon(Icons.Default.KeyboardArrowUp, contentDescription = "Subir")
                    }
                    IconButton(onClick = { acciones.onMover(foto.id, +1) }, enabled = !esUltima) {
                        Icon(Icons.Default.KeyboardArrowDown, contentDescription = "Bajar")
                    }
                    IconButton(onClick = { confirmarBorrado = true }) {
                        Icon(
                            Icons.Default.Delete,
                            contentDescription = "Borrar",
                            tint = MaterialTheme.colorScheme.error
                        )
                    }
                }
            }
        }
    }

    if (confirmarBorrado) {
        AlertDialog(
            onDismissRequest = { confirmarBorrado = false },
            title = { Text("¿Borrar la foto $numero?") },
            text = { Text("Se quitará del anexo fotográfico.") },
            confirmButton = {
                TextButton(onClick = {
                    acciones.onEliminar(foto.id)
                    confirmarBorrado = false
                }) { Text("Borrar", color = MaterialTheme.colorScheme.error) }
            },
            dismissButton = {
                TextButton(onClick = { confirmarBorrado = false }) { Text("Cancelar") }
            }
        )
    }
}
