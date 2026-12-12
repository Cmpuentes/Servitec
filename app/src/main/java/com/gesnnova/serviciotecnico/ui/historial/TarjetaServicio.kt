package com.gesnnova.serviciotecnico.ui.historial

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Divider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.gesnnova.serviciotecnico.data.local.EstadoServicio
import com.gesnnova.serviciotecnico.data.local.ServicioEntity
import com.gesnnova.serviciotecnico.ui.theme.InfoContainerDark
import com.gesnnova.serviciotecnico.ui.theme.InfoContainerLight
import com.gesnnova.serviciotecnico.ui.theme.OnInfoContainerDark
import com.gesnnova.serviciotecnico.ui.theme.OnInfoContainerLight
import com.gesnnova.serviciotecnico.ui.theme.OnSuccessContainerDark
import com.gesnnova.serviciotecnico.ui.theme.OnSuccessContainerLight
import com.gesnnova.serviciotecnico.ui.theme.OnWarningContainerDark
import com.gesnnova.serviciotecnico.ui.theme.OnWarningContainerLight
import com.gesnnova.serviciotecnico.ui.theme.SuccessContainerDark
import com.gesnnova.serviciotecnico.ui.theme.SuccessContainerLight
import com.gesnnova.serviciotecnico.ui.theme.WarningContainerDark
import com.gesnnova.serviciotecnico.ui.theme.WarningContainerLight
import java.time.format.DateTimeFormatter

//Formateador de fecha
private val formatoFecha = DateTimeFormatter.ofPattern("dd/MM/yyyy")

@Composable
fun TarjetaServicio(
    servicio: ServicioEntity,
    onClick: () -> Unit
){
    val colorScheme = MaterialTheme.colorScheme


    val fechaFormateada = servicio.fecha.format(formatoFecha)

    Card (
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 2.dp
        )
    ){
        Column (
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ){
            Row (
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ){
                Text(
                    text = servicio.numeroCaso.ifBlank { "Sin número de caso" },
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 18.sp,
                    color = colorScheme.onSurface
                )

                //Etiqueta de estado (Píldora)
                StatusPill(estado = servicio.estado)
            }

            Text(
                text = servicio.empresa.ifBlank { "Sin empresa" },
                style = MaterialTheme.typography.bodyLarge,
                color = colorScheme.onSurfaceVariant
            )

            Divider(modifier = Modifier.padding(vertical = 4.dp), thickness = 0.5.dp, color = colorScheme.outline.copy(alpha = 0.3f))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ){
                Text(
                    text = fechaFormateada,
                    fontSize = 12.sp,
                    color = colorScheme.onSurfaceVariant,
                    fontWeight = FontWeight.Medium
                )
            }
        }
    }
}

@Composable
fun StatusPill(estado: EstadoServicio) { // O el tipo de dato que uses para el estado
    val isDark = isSystemInDarkTheme()

    val (text, containerColor, contentColor) = when (estado) {
        EstadoServicio.FINALIZADO -> Triple(
            "Finalizado",
            if (isDark) SuccessContainerDark else SuccessContainerLight,
            if (isDark) OnSuccessContainerDark else OnSuccessContainerLight
        )
        EstadoServicio.PENDIENTE_FIRMAS -> Triple(
            "Pendiente de firmas",
            if (isDark) WarningContainerDark else WarningContainerLight,
            if (isDark) OnWarningContainerDark else OnWarningContainerLight
        )
        EstadoServicio.EN_PROGRESO -> Triple( // "En progreso"
            "En progreso",
            if (isDark) InfoContainerDark else InfoContainerLight,
            if (isDark) OnInfoContainerDark else OnInfoContainerLight
        )
    }

    Surface(
        color = containerColor,
        contentColor = contentColor,
        shape = RoundedCornerShape(50),
    ) {
        Text(
            text = text,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold
        )
    }
}