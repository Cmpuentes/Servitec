package com.gesnnova.serviciotecnico.ui.navegacion

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.gesnnova.serviciotecnico.PantallaCalibracion
import com.gesnnova.serviciotecnico.ui.ajustes.PantallaAjustes
import com.gesnnova.serviciotecnico.ui.historial.PantallaHistorial
import com.gesnnova.serviciotecnico.ui.servicio.PantallaServicio
import com.gesnnova.serviciotecnico.ui.splash.PantallaSplash

@Composable
fun ServitecNavHost(navController: NavHostController = rememberNavController()) {

    NavHost(navController = navController, startDestination = RutaSplash) {

        composable<RutaSplash> {
            PantallaSplash(
                onTerminar = {
                    navController.navigate(RutaHistorial) {
                        popUpTo<RutaSplash> { inclusive = true }
                    }
                }
            )
        }

        composable<RutaHistorial> {
            PantallaHistorial(
                onAbrirAjustes = { navController.navigate(RutaAjustes) },
                onAbrirServicio = { id -> navController.navigate(RutaServicio(id)) },
                onAbrirCalibracion = { navController.navigate(RutaCalibracion) }
            )

        }

        composable<RutaServicio> { entrada ->
            val ruta: RutaServicio = entrada.toRoute()
            PantallaServicio(
                onVolver = { navController.popBackStack() }
            )
        }

        composable<RutaAjustes> {
            PantallaAjustes(
                onVolver = { navController.popBackStack() }
            )
        }

        composable<RutaCalibracion> {
            PantallaCalibracion(
                onVolver = { navController.popBackStack() }
            )
        }
    }
}
