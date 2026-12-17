package com.gesnnova.serviciotecnico.modelo

/** Las cuatro firmas del cliente, cada una tomada en su momento. */
enum class TipoFirma {
    BACKUP,      // Firma 1: confirmación de backup (Pre-visita)
    PRESTAMO,    // Firma 2: equipo en préstamo (Cierre)
    ACEPTACION,  // Firma 3: aceptación del cliente (Cierre)
    INVENTARIO   // Firma 4: formato de inventario (Cierre)
}

/** De dónde salió la firma. */
enum class OrigenFirma { DIBUJO, IMAGEN }
