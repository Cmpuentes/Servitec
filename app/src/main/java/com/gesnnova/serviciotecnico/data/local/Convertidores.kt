package com.gesnnova.serviciotecnico.data.local

import androidx.room.TypeConverter
import java.time.LocalDate
import java.time.LocalTime

class Convertidores {
    @TypeConverter fun fechaATexto(fecha: LocalDate?): String? = fecha?.toString()
    @TypeConverter fun textoAFecha(texto: String?): LocalDate? = texto?.let(LocalDate::parse)

    @TypeConverter fun horaATexto(hora: LocalTime?): String? = hora?.toString()
    @TypeConverter fun textoAHora(texto: String?): LocalTime? = texto?.let(LocalTime::parse)
}