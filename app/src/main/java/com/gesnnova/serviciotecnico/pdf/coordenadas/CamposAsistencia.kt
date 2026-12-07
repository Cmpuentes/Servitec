package com.gesnnova.serviciotecnico.pdf.coordenadas

import com.gesnnova.serviciotecnico.pdf.coordenadas.CamposAsistencia.atencionDelTecnico1
import com.gesnnova.serviciotecnico.pdf.coordenadas.CamposAsistencia.atencionDelTecnico2
import com.gesnnova.serviciotecnico.pdf.coordenadas.CamposAsistencia.atencionDelTecnico3
import com.gesnnova.serviciotecnico.pdf.coordenadas.CamposAsistencia.atencionDelTecnico4
import com.gesnnova.serviciotecnico.pdf.coordenadas.CamposAsistencia.atencionDelTecnico5
import com.gesnnova.serviciotecnico.pdf.coordenadas.CamposAsistencia.problemaSolucionado1
import com.gesnnova.serviciotecnico.pdf.coordenadas.CamposAsistencia.problemaSolucionado2
import com.gesnnova.serviciotecnico.pdf.coordenadas.CamposAsistencia.problemaSolucionado3
import com.gesnnova.serviciotecnico.pdf.coordenadas.CamposAsistencia.problemaSolucionado4
import com.gesnnova.serviciotecnico.pdf.coordenadas.CamposAsistencia.problemaSolucionado5
import com.gesnnova.serviciotecnico.pdf.coordenadas.CamposAsistencia.respuestaSolicitud1
import com.gesnnova.serviciotecnico.pdf.coordenadas.CamposAsistencia.respuestaSolicitud2
import com.gesnnova.serviciotecnico.pdf.coordenadas.CamposAsistencia.respuestaSolicitud3
import com.gesnnova.serviciotecnico.pdf.coordenadas.CamposAsistencia.respuestaSolicitud4
import com.gesnnova.serviciotecnico.pdf.coordenadas.CamposAsistencia.respuestaSolicitud5
import com.gesnnova.serviciotecnico.pdf.coordenadas.CamposAsistencia.satisfaccionGlobalServicio1
import com.gesnnova.serviciotecnico.pdf.coordenadas.CamposAsistencia.satisfaccionGlobalServicio2
import com.gesnnova.serviciotecnico.pdf.coordenadas.CamposAsistencia.satisfaccionGlobalServicio3
import com.gesnnova.serviciotecnico.pdf.coordenadas.CamposAsistencia.satisfaccionGlobalServicio4
import com.gesnnova.serviciotecnico.pdf.coordenadas.CamposAsistencia.satisfaccionGlobalServicio5

object CamposAsistencia {

    val referenciaCaso = Caja(x = 310f, y = 713f, ancho = 270f, alto = 13f)
    val serieDeEquipo = Caja(x = 310f, y = 690f, ancho = 270f, alto = 13f)
    val marcaModelo = Caja(x = 310f, y = 667f, ancho = 270f, alto = 13f)
    //val datosDelegacion = Caja(x = 22f, y = 667f, ancho = 280f, alto = 59f)
    val empresa = Caja(x = 60f, y = 643f, ancho = 280f, alto = 13f)
    val personaContacto = Caja(x = 93f, y = 629f, ancho = 280f, alto = 13f)
    val direccionCiudad = Caja(x = 95f, y = 615f, ancho = 280f, alto = 13f)
    val nit = Caja(x = 40f, y = 602f, ancho = 280f, alto = 13f)
    val dia = Caja(x = 330f, y = 645f, ancho = 20f, alto = 11f)
    val mes = Caja(x = 360f, y = 645f, ancho = 20f, alto = 11f)
    val anio = Caja(x = 390f, y = 645f, ancho = 30f, alto = 11f)
    val horaLlegada = Caja(x = 366f, y = 631f, ancho = 20f, alto = 11f)
    val minutoLlegada = Caja(x = 396f, y = 631f, ancho = 20f, alto = 11f)
    val horaSalida = Caja(x = 366f, y = 617f, ancho = 20f, alto = 11f)
    val minutoSalida = Caja(x = 396f, y = 617f, ancho = 20f, alto = 11f)
    val tiempoIntervencion = Caja(x = 396f, y = 604f, ancho = 40f, alto = 11f)
    val nombreTecnico = Caja(x = 22f, y = 578f, ancho = 280f, alto = 13f)
    val motivoAsistencia = Caja (x = 22f, y = 555f, ancho = 568f, alto = 13f)
    val diagnostico = Caja(x = 22f, y = 520f, ancho = 568f, alto = 25f, renglones = 2)
    val sistemaOperativoSi = Caja(x = 440f, y = 500f, ancho = 20f, alto = 9f)
    val sistemaOperativoNo = Caja(x = 470f, y = 500f, ancho = 20f, alto = 9f)
    val mediosInstalacionSi = Caja(x = 375f, y = 486f, ancho = 20f, alto = 9f)
    val mediosInstalacionNo = Caja(x = 405f, y = 486f, ancho = 20f, alto = 9f)
    val aplicacionesReinstalarSi = Caja(x = 488f, y = 479f, ancho = 20f, alto = 9f)
    val aplicacionesReinstalarNo = Caja(x = 519f, y = 479f, ancho = 20f, alto = 9f)
    val copiaSeguridadSi = Caja(x = 370f, y = 464f, ancho = 20f, alto = 9f)
    val copiaSeguridadNo = Caja(x = 400f, y = 464f, ancho = 20f, alto = 9f)
    val backUpInformacionSi = Caja(x = 276f, y = 450f, ancho = 20f, alto = 9f)
    val backUpInformacionNo = Caja(x = 302f, y = 450f, ancho = 20f, alto = 9f)
    val backUpInformacionFirma = Caja(x = 385f, y = 450f, ancho = 85f, alto = 15f)
    val backUpInformacionCc = Caja(x = 495f, y = 450f, ancho = 85f, alto = 15f)
    val trabajoRealizado = Caja(x = 22f, y = 358f, ancho = 568f, alto = 67f, renglones = 5)
    val observaciones = Caja(x = 22f, y = 279f, ancho = 568f, alto = 67f, renglones = 5)
    val equipoPrestamoSi = Caja(x = 294f, y = 177f, ancho = 20f, alto = 9f)
    val equipoPrestamoNo = Caja(x = 322f, y = 177f, ancho = 20f, alto = 9f)
    val equipoPrestamoFirma = Caja(x = 410f, y = 177f, ancho = 60f, alto = 15f)
    val equipoPrestamoCc = Caja(x = 500f, y = 177f, ancho = 60f, alto = 15f)
    val funcionalidadEquipoSi = Caja(x = 341f, y = 158f, ancho = 20f, alto = 9f)
    val funcionalidadEquipoNo = Caja(x = 374f, y = 158f, ancho = 20f, alto = 9f)
    val satisfaccionGlobalServicio1 = Caja(x = 138f, y = 113f, ancho = 7f, alto = 8f)
    val satisfaccionGlobalServicio2 = Caja(x = 148f, y = 113f, ancho = 7f, alto = 8f)
    val satisfaccionGlobalServicio3 = Caja(x = 158f, y = 113f, ancho = 7f, alto = 8f)
    val satisfaccionGlobalServicio4 = Caja(x = 168f, y = 113f, ancho = 7f, alto = 8f)
    val satisfaccionGlobalServicio5 = Caja(x = 178f, y = 113f, ancho = 7f, alto = 8f)
    val atencionDelTecnico1 = Caja(x = 138f, y = 105f, ancho = 7f, alto = 8f)
    val atencionDelTecnico2 = Caja(x = 148f, y = 105f, ancho = 7f, alto = 8f)
    val atencionDelTecnico3 = Caja(x = 158f, y = 105f, ancho = 7f, alto = 8f)
    val atencionDelTecnico4 = Caja(x = 168f, y = 105f, ancho = 7f, alto = 8f)
    val atencionDelTecnico5 = Caja(x = 178f, y = 105f, ancho = 7f, alto = 8f)
    val problemaSolucionado1 = Caja(x = 138f, y = 97f, ancho = 7f, alto = 8f)
    val problemaSolucionado2 = Caja(x = 148f, y = 97f, ancho = 7f, alto = 8f)
    val problemaSolucionado3 = Caja(x = 158f, y = 97f, ancho = 7f, alto = 8f)
    val problemaSolucionado4 = Caja(x = 168f, y = 97f, ancho = 7f, alto = 8f)
    val problemaSolucionado5 = Caja(x = 178f, y = 97f, ancho = 7f, alto = 8f)
    val respuestaSolicitud1 = Caja(x = 138f, y = 90f, ancho = 7f, alto = 8f)
    val respuestaSolicitud2 = Caja(x = 148f, y = 90f, ancho = 7f, alto = 8f)
    val respuestaSolicitud3 = Caja(x = 158f, y = 90f, ancho = 7f, alto = 8f)
    val respuestaSolicitud4 = Caja(x = 168f, y = 90f, ancho = 7f, alto = 8f)
    val respuestaSolicitud5 = Caja(x = 178f, y = 90f, ancho = 7f, alto = 8f)
    val firmaCliente = Caja(x = 50f, y = 63f, ancho = 150f, alto = 20f)
    val nombreCliente = Caja(x = 52f, y = 46f, ancho = 150f, alto = 13f)
    val ccCliente = Caja(x = 50f, y = 29f, ancho = 150f, alto = 13f)
    val firmaTecnico = Caja(x = 335f, y = 63f, ancho = 150f, alto = 20f)
    val nombreTec = Caja(x = 337f, y = 46f, ancho = 150f, alto = 13f)
    val ccTecnico = Caja(x = 335f, y = 29f, ancho = 150f, alto = 13f)

    val campos = listOf(
        referenciaCaso,
        serieDeEquipo,
        marcaModelo,
        //datosDelegacion,
        empresa,
        personaContacto,
        direccionCiudad,
        nit,
        dia,
        mes,
        anio,
        horaLlegada,
        minutoLlegada,
        horaSalida,
        minutoSalida,
        tiempoIntervencion,
        nombreTecnico,
        motivoAsistencia,
        diagnostico,
        sistemaOperativoSi,
        sistemaOperativoNo,
        mediosInstalacionSi,
        mediosInstalacionNo,
        aplicacionesReinstalarSi,
        aplicacionesReinstalarNo,
        copiaSeguridadSi,
        copiaSeguridadNo,
        backUpInformacionSi,
        backUpInformacionNo,
        backUpInformacionFirma,
        backUpInformacionCc,
        trabajoRealizado,
        observaciones,
        equipoPrestamoSi,
        equipoPrestamoNo,
        equipoPrestamoFirma,
        equipoPrestamoCc,
        funcionalidadEquipoSi,
        funcionalidadEquipoNo,
        satisfaccionGlobalServicio1,
        satisfaccionGlobalServicio2,
        satisfaccionGlobalServicio3,
        satisfaccionGlobalServicio4,
        satisfaccionGlobalServicio5,
        atencionDelTecnico1,
        atencionDelTecnico2,
        atencionDelTecnico3,
        atencionDelTecnico4,
        atencionDelTecnico5,
        problemaSolucionado1,
        problemaSolucionado2,
        problemaSolucionado3,
        problemaSolucionado4,
        problemaSolucionado5,
        respuestaSolicitud1,
        respuestaSolicitud2,
        respuestaSolicitud3,
        respuestaSolicitud4,
        respuestaSolicitud5,
        firmaCliente,
        nombreCliente,
        ccCliente,
        firmaTecnico,
        nombreTec,
        ccTecnico
    )

    val satisfaccionGlobal = listOf(
        satisfaccionGlobalServicio1, satisfaccionGlobalServicio2, satisfaccionGlobalServicio3,
        satisfaccionGlobalServicio4, satisfaccionGlobalServicio5
    )

    val atencionTecnico = listOf(
        atencionDelTecnico1, atencionDelTecnico2, atencionDelTecnico3,
        atencionDelTecnico4, atencionDelTecnico5
    )

    val problemaSolucionado = listOf(
        problemaSolucionado1, problemaSolucionado2, problemaSolucionado3,
        problemaSolucionado4, problemaSolucionado5
    )

    val tiempoRespuesta = listOf(
        respuestaSolicitud1, respuestaSolicitud2, respuestaSolicitud3,
        respuestaSolicitud4, respuestaSolicitud5
    )

}

