package com.gesnnova.serviciotecnico.ui.componentes

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun PreguntaSiNo(
  pregunta: String,
  valor: Boolean?,
  onCambio: (Boolean) -> Unit,
  modifier: Modifier = Modifier
){
    Column (
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ){

        Text(
            text = pregunta,
            style = MaterialTheme.typography.bodyMedium
        )

        SelectorSegmentado(
            opciones = listOf(true, false),
            seleccion = valor,
            texto = { if (it) "Sí" else "No" },
            onSeleccion = onCambio
        )
    }
}