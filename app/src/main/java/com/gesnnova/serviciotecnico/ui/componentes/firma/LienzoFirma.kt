package com.gesnnova.serviciotecnico.ui.componentes.firma

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.content.pm.ActivityInfo
import android.graphics.Bitmap
import android.graphics.Paint
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.asAndroidPath
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import kotlin.math.roundToInt

/** Un trazo es la lista de puntos por los que pasó el dedo sin levantarse. */
private typealias Trazo = List<Offset>

/**
 * Pantalla completa, en horizontal, para firmar con el dedo.
 * Al aceptar, entrega la firma como Bitmap con fondo transparente y recortado.
 */
@Composable
fun LienzoFirma(
    titulo: String,
    onAceptar: (Bitmap) -> Unit,
    onCancelar: () -> Unit
) {
    // Girar a horizontal mientras el lienzo está abierto
    val actividad = LocalContext.current.buscarActividad()
    DisposableEffect(Unit) {
        actividad?.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE
        onDispose {
            // Al girar, Android recrea la actividad y este bloque se ejecuta.
            // Solo se libera la orientación cuando el lienzo se cierra de verdad.
            if (actividad?.isChangingConfigurations != true) {
                actividad?.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
            }
        }
    }

    val trazos = remember { mutableStateListOf<Trazo>() }
    var trazoActual by remember { mutableStateOf<Trazo>(emptyList()) }
    val grosor = with(LocalDensity.current) { 3.dp.toPx() }

    Dialog(
        onDismissRequest = onCancelar,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.surface) {
            Row(modifier = Modifier.fillMaxSize().padding(16.dp)) {

                // ---------- El papel ----------
                // Siempre blanco con tinta negra, también en modo oscuro:
                // es lo que se imprime en el PDF.
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color.White)
                ) {
                    Canvas(
                        modifier = Modifier
                            .fillMaxSize()
                            .pointerInput(Unit) {
                                awaitEachGesture {
                                    // El trazo empieza apenas el dedo toca la pantalla
                                    val inicio = awaitFirstDown()
                                    inicio.consume()
                                    var trazo = listOf(inicio.position)
                                    trazoActual = trazo
                                    while (true) {
                                        val evento = awaitPointerEvent()
                                        val cambio = evento.changes.firstOrNull { it.id == inicio.id } ?: break
                                        if (!cambio.pressed) break
                                        trazo = trazo + cambio.position
                                        trazoActual = trazo
                                        cambio.consume()
                                    }
                                    trazos.add(trazo)
                                    trazoActual = emptyList()
                                }
                            }
                    ) {
                        // Línea guía para firmar
                        val yLinea = size.height * 0.75f
                        drawLine(
                            color = Color.LightGray,
                            start = Offset(24f, yLinea),
                            end = Offset(size.width - 24f, yLinea),
                            strokeWidth = 2f
                        )
                        val estilo = Stroke(width = grosor, cap = StrokeCap.Round, join = StrokeJoin.Round)
                        trazos.forEach { drawPath(construirTrazo(it), Color.Black, style = estilo) }
                        if (trazoActual.isNotEmpty()) drawPath(construirTrazo(trazoActual), Color.Black, style = estilo)
                    }
                    Text(
                        text = titulo,
                        modifier = Modifier.align(Alignment.TopStart).padding(12.dp),
                        style = MaterialTheme.typography.labelLarge,
                        color = Color.Gray
                    )
                    Text(
                        text = "Firme sobre la línea",
                        modifier = Modifier.align(Alignment.BottomCenter).padding(8.dp),
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.Gray
                    )
                }

                // ---------- Botones ----------
                Column(
                    modifier = Modifier
                        .width(160.dp)
                        .fillMaxHeight()
                        .padding(start = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterVertically)
                ) {
                    Button(
                        onClick = { trazosABitmap(trazos, grosor)?.let(onAceptar) },
                        enabled = trazos.isNotEmpty(),
                        modifier = Modifier.fillMaxWidth()
                    ) { Text("Aceptar") }
                    OutlinedButton(
                        onClick = { trazos.removeAt(trazos.lastIndex) },
                        enabled = trazos.isNotEmpty(),
                        modifier = Modifier.fillMaxWidth()
                    ) { Text("Deshacer") }
                    OutlinedButton(
                        onClick = { trazos.clear() },
                        enabled = trazos.isNotEmpty(),
                        modifier = Modifier.fillMaxWidth()
                    ) { Text("Limpiar") }
                    TextButton(onClick = onCancelar, modifier = Modifier.fillMaxWidth()) {
                        Text("Cancelar")
                    }
                }
            }
        }
    }
}

/** Convierte los puntos de un trazo en una línea suave (curvas entre puntos medios). */
private fun construirTrazo(puntos: Trazo): Path = Path().apply {
    if (puntos.isEmpty()) return@apply
    moveTo(puntos[0].x, puntos[0].y)
    if (puntos.size == 1) {
        // Un toque sin arrastrar: un punto
        lineTo(puntos[0].x + 0.1f, puntos[0].y)
        return@apply
    }
    for (i in 1 until puntos.size) {
        val anterior = puntos[i - 1]
        val actual = puntos[i]
        quadraticBezierTo(
            anterior.x, anterior.y,
            (anterior.x + actual.x) / 2, (anterior.y + actual.y) / 2
        )
    }
    lineTo(puntos.last().x, puntos.last().y)
}

/**
 * Dibuja los trazos en un Bitmap transparente, recortado al borde de la firma
 * con un pequeño margen. Así la firma ocupa todo el espacio de su caja en el PDF.
 */
private fun trazosABitmap(trazos: List<Trazo>, grosor: Float): Bitmap? {
    val puntos = trazos.flatten()
    if (puntos.isEmpty()) return null

    val margen = grosor * 2
    val izquierda = puntos.minOf { it.x } - margen
    val arriba = puntos.minOf { it.y } - margen
    val ancho = (puntos.maxOf { it.x } + margen - izquierda).roundToInt().coerceAtLeast(1)
    val alto = (puntos.maxOf { it.y } + margen - arriba).roundToInt().coerceAtLeast(1)

    val bitmap = Bitmap.createBitmap(ancho, alto, Bitmap.Config.ARGB_8888)
    val lienzo = android.graphics.Canvas(bitmap)
    lienzo.translate(-izquierda, -arriba)

    val pincel = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = android.graphics.Color.BLACK
        style = Paint.Style.STROKE
        strokeWidth = grosor
        strokeCap = Paint.Cap.ROUND
        strokeJoin = Paint.Join.ROUND
    }
    trazos.forEach { lienzo.drawPath(construirTrazo(it).asAndroidPath(), pincel) }
    return bitmap
}

/** Busca la Activity detrás de un Context de Compose. */
private tailrec fun Context.buscarActividad(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.buscarActividad()
    else -> null
}
