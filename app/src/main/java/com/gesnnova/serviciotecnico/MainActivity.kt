package com.gesnnova.serviciotecnico

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.FileProvider
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.gesnnova.serviciotecnico.data.local.ServicioDao
import com.gesnnova.serviciotecnico.data.local.ServicioEntity
import com.gesnnova.serviciotecnico.data.repositorio.AjustesRepositorio
import com.gesnnova.serviciotecnico.data.repositorio.AjustesTecnico
import com.gesnnova.serviciotecnico.pdf.CalibrationGridGenerator
import com.gesnnova.serviciotecnico.pdf.GeneradorReporte
import com.gesnnova.serviciotecnico.pdf.TipoServicio
import com.gesnnova.serviciotecnico.pdf.coordenadas.VerificadorCajas
import com.gesnnova.serviciotecnico.pdf.datosDePrueba
import com.gesnnova.serviciotecnico.ui.theme.ServiciotecnicoTheme
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    @Inject lateinit var servicioDao: ServicioDao
    @Inject lateinit var ajustesRepositorio: AjustesRepositorio

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ServiciotecnicoTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    PantallaCalibracion(servicioDao, ajustesRepositorio)
                }
            }
        }
    }
}

@Composable
fun PantallaCalibracion( servicioDao: ServicioDao, ajustesRepositorio: AjustesRepositorio){
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var generando by remember { mutableStateOf(false) }
    var estado by remember { mutableStateOf("") }

    val ajustes by ajustesRepositorio.ajustes.collectAsStateWithLifecycle(initialValue = AjustesTecnico())



    Column (
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ){

        Text("Técnico: ${ajustes.nombre.ifBlank { "(sin configurar)" }}")

        Button(
            enabled = !generando,
            onClick = {
                scope.launch {
                    generando = true
                    estado = "Generando..."
                    //El trabajo con archivos va fuera del hilo princiopal.
                    val resultado = runCatching {
                        withContext(Dispatchers.IO) { CalibrationGridGenerator.generar(context) }
                    }
                    generando = false
                    resultado.onSuccess { archivo ->
                        estado = "Listo: ${archivo.name}"
                        abrirPdf(context, archivo)
                    }
                        .onFailure { error ->
                            estado = "Error: ${error.message}"
                        }
                }
            }
        ) {
            Text("Generar cuadrícula")
        }

        Button(
            enabled = !generando,
            onClick = {
                scope.launch {
                    generando = true
                    estado = "Generando..."
                    //El trabajo con archivos va fuera del hilo princiopal.
                    val resultado = runCatching {
                        withContext(Dispatchers.IO) { VerificadorCajas.generar(context) }
                    }
                    generando = false
                    resultado.onSuccess { archivo ->
                        estado = "Listo: ${archivo.name}"
                        abrirPdf(context, archivo)
                    }
                        .onFailure { error ->
                            estado = "Error: ${error.message}"
                        }
                }
            }
        ) {
            Text("Verificar cajas")
        }

        Button(
            enabled = !generando,
            onClick ={
                scope.launch {
                    generando = true
                    estado = "Generando..."
                    //El trabajo con archivos va fuera del hilo princiopal.
                    val resultado = runCatching {
                        withContext(Dispatchers.IO) {
                            //GeneradorPrueba.generar(context)
                            GeneradorReporte.generar(context, datosDePrueba(context))
                        }
                    }
                    generando = false
                    resultado.onSuccess { archivo ->
                        estado = "Listo: ${archivo.name}"
                        abrirPdf(context, archivo)
                    }
                        .onFailure { error ->
                            estado = "Error: ${error.message}"
                        }
                }
            }
        ) {
            Text("Generar prueba")
        }

        Button(
            onClick = {
                scope.launch {
                    val servicio = ServicioEntity(
                        numeroCaso = "INC000123456",
                        empresa = "Compañía Ñandú S.A.S.",
                        contacto = "María Fernanda Pérez",
                        tipoServicio = TipoServicio.PREVENTIVO
                    )
                    val id = servicioDao.insertar(servicio)
                    estado = "Servicio guardado con id $id"
                }
            }
        ) {
            Text("Crear servicio de prueba")
        }

        Button(
            onClick = {
                scope.launch {
                    ajustesRepositorio.guardarNombre("Carlos Mario")
                    estado = "Nombre guardado"
                }
            }
        ) {
            Text("Guardar nombre técnico")
        }

        Spacer(Modifier.height(16.dp))
        Text(estado)
    }
}

/** Abre el PDF con cualquier visor instalado, compartiéndolo vía FileProvider. */
fun abrirPdf(context: Context, archivo: File){
    val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", archivo)
    val intent = Intent(Intent.ACTION_VIEW)
        .setDataAndType(uri, "application/pdf")
        .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
    try{
        context.startActivity(Intent.createChooser(intent, "Abrir PDF"))
    }catch (e: ActivityNotFoundException){
        Toast.makeText(context, "No hay visor de PDF instalado", Toast.LENGTH_SHORT).show()
    }
}

