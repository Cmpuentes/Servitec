package com.gesnnova.serviciotecnico.ui.componentes

import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.OutlinedTextField
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType

@Composable
fun CampoTexto(
    valor: String,
    onCambio: (String) -> Unit,
    etiqueta: String,
    modifier: Modifier = Modifier,
    teclado: KeyboardType = KeyboardType.Text,
    mayusculas: KeyboardCapitalization = KeyboardCapitalization.None,
    unaLinea: Boolean = true
    ){
    OutlinedTextField(
        value = valor,
        onValueChange = onCambio,
        label = { androidx.compose.material3.Text(etiqueta) },
        modifier = modifier,
        keyboardOptions = KeyboardOptions.Default.copy(
            capitalization = mayusculas,
            keyboardType = teclado,
            imeAction = ImeAction.Next
        ),
        singleLine = unaLinea
    )
}
