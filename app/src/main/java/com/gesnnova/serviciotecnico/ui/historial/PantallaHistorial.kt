package com.gesnnova.serviciotecnico.ui.historial

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun PantallaHistorial(
    onAbrirAjustes: () -> Unit,
    onAbrirServicio: (Long) -> Unit,
    onAbrirCalibracion: () -> Unit
){
    val id = 1L
    Column (
        modifier = Modifier.fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ){
        Text("Historial")
        Spacer(modifier = Modifier.height(16.dp))
        Button(
            onClick = { onAbrirAjustes() }
        ) {
            Text("Ajustes")
        }
        Button(
            onClick = { onAbrirServicio(id) }
        ) {
            Text("Abrir servicio de prueba")
        }
        Button(
            onClick = { onAbrirCalibracion() }
        ) {
            Text("Calibración")
        }
    }
}