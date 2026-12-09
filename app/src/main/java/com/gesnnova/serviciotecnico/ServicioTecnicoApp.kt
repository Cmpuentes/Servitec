package com.gesnnova.serviciotecnico

import android.app.Application
import com.tom_roush.pdfbox.android.PDFBoxResourceLoader
import dagger.hilt.android.HiltAndroidApp

/**
 * Clase Application: se ejecuta una sola vez al arrancar la app.
 * PdfBox-Android necesita inicializarse con el Context antes de usarse
 * (carga sus recursos internos: fuentes base, tablas de codificación, etc.).
 */

@HiltAndroidApp
class ServicioTecnicoApp: Application(){

    override fun onCreate(){
        super.onCreate()
        PDFBoxResourceLoader.init(applicationContext);
    }
}

