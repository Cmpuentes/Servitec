package com.gesnnova.serviciotecnico.ui.componentes

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.gesnnova.serviciotecnico.pdf.ItemChecklist

/**
 * Una actividad del checklist de inventario con sus dos respuestas:
 * si se realizó y si se tomó foto de la evidencia.
 * Recibe el ítem completo y devuelve el ítem modificado.
 */
@Composable
fun FilaChecklist(
    actividad: String,
    item: ItemChecklist,
    onCambio: (ItemChecklist) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Text(
            text = actividad,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Medium
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            OpcionChecklist(
                titulo = "Realizado",
                valor = item.realizado,
                onCambio = { valor -> onCambio(item.copy(realizado = valor)) },
                modifier = Modifier.weight(1f)
            )
            OpcionChecklist(
                titulo = "Foto",
                valor = item.foto,
                onCambio = { valor -> onCambio(item.copy(foto = valor)) },
                modifier = Modifier.weight(1f)
            )
        }
    }
}

// Un selector Sí/No pequeño con su título encima. Solo lo usa FilaChecklist.
@Composable
private fun OpcionChecklist(
    titulo: String,
    valor: Boolean?,
    onCambio: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(
            text = titulo,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        SelectorSegmentado(
            opciones = listOf(true, false),
            seleccion = valor,
            texto = { if (it) "Sí" else "No" },
            onSeleccion = onCambio
        )
    }
}
