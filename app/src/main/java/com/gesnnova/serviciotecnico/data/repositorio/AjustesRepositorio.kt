package com.gesnnova.serviciotecnico.data.repositorio

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AjustesRepositorio @Inject constructor(
    private val dataStore: DataStore<Preferences>
){
    // Las claves: el "nombre de la columna" de cada valor
    private object Claves{
        val NOMBRE = stringPreferencesKey("nombre_tecnico")
        val CEDULA = stringPreferencesKey("cedula_tecnico")
        val RUTA_FIRMA = stringPreferencesKey("ruta_firma")
    }

    // Lectura: un Flow que emite los ajustes cada vez que cambian
    val ajustes: Flow<AjustesTecnico> = dataStore.data.map { preferencias ->
        AjustesTecnico(
            nombre = preferencias[Claves.NOMBRE] ?: "",
            cedula = preferencias[Claves.CEDULA] ?: "",
            rutaFirma = preferencias[Claves.RUTA_FIRMA]
        )
    }
    // Escritura
    suspend fun guardarNombre(nombre: String) {
        dataStore.edit { preferencias -> preferencias[Claves.NOMBRE] = nombre }
    }

    suspend fun guardarCedula(cedula: String){
        dataStore.edit {preferencias ->
            preferencias[Claves.CEDULA] = cedula
        }
    }

    suspend fun guardarRutaFirma(ruta: String?){
        dataStore.edit{preferencias ->
            if (ruta == null){
                preferencias.remove(Claves.RUTA_FIRMA)
            }else{
                preferencias[Claves.RUTA_FIRMA] = ruta
            }
        }
    }
}


