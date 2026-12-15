package com.gesnnova.serviciotecnico.modelo

// Cada opción guarda el texto que se imprime en el formato.
enum class TipoServicio(val texto: String) {
    PREVENTIVO("Mantenimiento preventivo"),
    CORRECTIVO("Mantenimiento correctivo")
}

enum class TipoEquipo { PORTATIL, PC }
enum class EstadoEquipo { OPERABLE, NO_OPERABLE }