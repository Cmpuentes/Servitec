package com.gesnnova.serviciotecnico.data.local

import com.gesnnova.serviciotecnico.pdf.ItemChecklist

/**
 * Preventivo: marca como realizadas todas las actividades que aún no tienen respuesta.
 * Respeta las que ya se marcaron (incluido un "No" a propósito) y no toca la columna de fotos.
 */
fun ServicioEntity.marcarChecklistCompleto(): ServicioEntity {
    fun ItemChecklist.hecho() = copy(realizado = realizado ?: true)

    return copy(
        limpiezaVirus = limpiezaVirus ?: true,
        limpiezaInternaExterna = limpiezaInternaExterna.hecho(),
        parchesRevisionSo = parchesRevisionSo.hecho(),
        desfragmentacion = desfragmentacion.hecho(),
        pruebaUefi = pruebaUefi.hecho(),
        actualizacionDrivers = actualizacionDrivers.hecho(),
        eliminacionTemporales = eliminacionTemporales.hecho(),
        limpiezaVentiladores = limpiezaVentiladores.hecho(),
        diagnosticoAsesoria = diagnosticoAsesoria.hecho(),
        revisionArranque = revisionArranque.hecho()
    )
}
