package com.gesnnova.serviciotecnico.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters

@Database(entities = [ServicioEntity::class, FirmaEntity::class], version = 3, exportSchema = false)
@TypeConverters(Convertidores::class)
abstract class ServitecDatabase: RoomDatabase() {
    abstract fun servicioDao(): ServicioDao
    abstract fun firmaDao(): FirmaDao
}
