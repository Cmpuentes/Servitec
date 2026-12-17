package com.gesnnova.serviciotecnico.modelo

/**
 * El estado se calcula solo a partir de lo que falta (ver Validacion.kt),
 * salvo FINALIZADO, que se asigna al generar el reporte final.
 */
enum class EstadoServicio {
    EN_PROGRESO,        // Faltan datos
    PENDIENTE_FIRMAS,   // Los datos están completos, solo faltan firmas
    LISTO,              // Todo completo, falta tocar "Finalizar"
    FINALIZADO          // Reporte final generado
}
