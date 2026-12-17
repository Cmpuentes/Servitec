package com.gesnnova.serviciotecnico.data.repositorio

import com.gesnnova.serviciotecnico.data.local.FirmaEntity
import com.gesnnova.serviciotecnico.data.local.FotoEntity
import com.gesnnova.serviciotecnico.data.local.ServicioEntity
import com.gesnnova.serviciotecnico.modelo.TipoFirma
import com.gesnnova.serviciotecnico.pdf.CondicionesGenerales
import com.gesnnova.serviciotecnico.pdf.Calificaciones
import com.gesnnova.serviciotecnico.pdf.Checklist
import com.gesnnova.serviciotecnico.pdf.Cliente
import com.gesnnova.serviciotecnico.pdf.DatosReporte
import com.gesnnova.serviciotecnico.pdf.Equipo
import com.gesnnova.serviciotecnico.pdf.FirmaCliente
import com.gesnnova.serviciotecnico.pdf.FirmasCliente
import com.gesnnova.serviciotecnico.pdf.FotoReporte
import com.gesnnova.serviciotecnico.pdf.PreVisita
import com.gesnnova.serviciotecnico.pdf.Tecnico
import com.gesnnova.serviciotecnico.pdf.TiemposServicio
import com.gesnnova.serviciotecnico.pdf.Trabajo
import java.io.File

/**
 * Convierte un servicio guardado (forma plana de la base de datos) en los datos
 * que necesita el generador del PDF (forma agrupada por secciones).
 * Cada campo va a su gemelo: los nombres coinciden a propósito.
 */
fun ServicioEntity.aDatosReporte(
    tecnico: AjustesTecnico,
    firmas: Map<TipoFirma, FirmaEntity> = emptyMap(),
    fotos: List<FotoEntity> = emptyList()
): DatosReporte {

    // Cada firma con su imagen y su firmante. Si falta, sale sin imagen
    // y con el nombre y la cédula del contacto.
    fun firma(tipo: TipoFirma): FirmaCliente =
        firmas[tipo]?.let { FirmaCliente(archivo = File(it.ruta), nombre = it.nombre, cedula = it.cedula) }
            ?: FirmaCliente(archivo = null, nombre = contacto, cedula = cedulaContacto)

    return DatosReporte(
        numeroCaso = numeroCaso,
        tipoServicio = tipoServicio,
        cliente = Cliente(
            empresa = empresa,
            nit = nit,
            contacto = contacto,
            cedulaContacto = cedulaContacto,
            direccion = direccion,
            ciudad = ciudad
        ),
        tiempos = TiemposServicio(
            fecha = fecha,
            horaLlegada = horaLlegada,
            horaSalida = horaSalida
        ),
        equipo = Equipo(
            tipo = tipoEquipo,
            serial = serial,
            marca = marca,
            modelo = modelo,
            procesador = procesador,
            memoriaRam = memoriaRam,
            discoDuro = discoDuro,
            unidadOptica = unidadOptica,
            sistemaOperativo = sistemaOperativo,
            monitor = monitor,
            serialMonitor = serialMonitor,
            teclado = teclado,
            serialTeclado = serialTeclado
        ),
        tecnico = Tecnico(
            nombre = tecnico.nombre,
            cedula = tecnico.cedula,
            firma = tecnico.rutaFirma?.let { File(it) }
        ),
        preVisita = PreVisita(
            claveOriginalSo = claveOriginalSo,
            mediosInstalacion = mediosInstalacion,
            licenciasAplicaciones = licenciasAplicaciones,
            copiaSeguridad = copiaSeguridad,
            confirmaBackup = confirmaBackup
        ),
        trabajo = Trabajo(
            diagnostico = diagnostico,
            trabajoRealizado = trabajoRealizado,
            observaciones = observaciones,
            observacionesInventario = observacionesInventario
        ),
        condiciones = CondicionesGenerales(
            equipoPrestamo = equipoPrestamo,
            confirmaFuncionalidad = confirmaFuncionalidad
        ),
        calificaciones = Calificaciones(
            satisfaccionGlobal = satisfaccionGlobal,
            atencionTecnico = atencionTecnico,
            problemaSolucionado = problemaSolucionado,
            tiempoRespuesta = tiempoRespuesta
        ),
        checklist = Checklist(
            antivirusCorporativo = antivirusCorporativo,
            antivirusOtro = antivirusOtro,
            antivirus = antivirus,
            antivirusOtroNombre = antivirusOtroNombre,
            limpiezaVirus = limpiezaVirus,
            limpiezaInternaExterna = limpiezaInternaExterna,
            parchesRevisionSo = parchesRevisionSo,
            desfragmentacion = desfragmentacion,
            pruebaUefi = pruebaUefi,
            actualizacionDrivers = actualizacionDrivers,
            eliminacionTemporales = eliminacionTemporales,
            limpiezaVentiladores = limpiezaVentiladores,
            diagnosticoAsesoria = diagnosticoAsesoria,
            revisionArranque = revisionArranque,
            estadoEquipo = estadoEquipo
        ),
        firmas = FirmasCliente(
            backup = firma(TipoFirma.BACKUP),
            prestamo = firma(TipoFirma.PRESTAMO),
            aceptacion = firma(TipoFirma.ACEPTACION),
            inventario = firma(TipoFirma.INVENTARIO)
        ),
        // En el orden del anexo; sin leyenda, "Evidencia N"
        fotos = fotos.mapIndexed { indice, foto ->
            FotoReporte(
                archivo = File(foto.ruta),
                leyenda = foto.leyenda.ifBlank { "Evidencia ${indice + 1}" }
            )
        }
    )
}
