package com.gesnnova.serviciotecnico.ui.componentes

import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset

fun LocalDate.aMilisUtc(): Long =
    atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()

fun Long.aLocalDateUtc(): LocalDate =
    Instant.ofEpochMilli(this).atZone(ZoneOffset.UTC).toLocalDate()