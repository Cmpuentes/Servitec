package com.gesnnova.serviciotecnico.ui.componentes

import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import java.time.LocalTime

/**
 * Diálogo para elegir una hora en formato de 24 horas.
 * Devuelve la hora elegida con onAceptar; Cancelar o tocar fuera solo cierra.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DialogoHora(
    horaInicial: LocalTime?,
    onAceptar: (LocalTime) -> Unit,
    onCerrar: () -> Unit
) {
    val estado = rememberTimePickerState(
        initialHour = horaInicial?.hour ?: LocalTime.now().hour,
        initialMinute = horaInicial?.minute ?: 0,
        is24Hour = true
    )
    AlertDialog(
        onDismissRequest = onCerrar,
        confirmButton = {
            TextButton(onClick = {
                onAceptar(LocalTime.of(estado.hour, estado.minute))
                onCerrar()
            }) { Text("Aceptar") }
        },
        dismissButton = { TextButton(onClick = onCerrar) { Text("Cancelar") } },
        text = { TimePicker(state = estado) }
    )
}
