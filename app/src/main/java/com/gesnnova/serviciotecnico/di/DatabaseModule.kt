package com.gesnnova.serviciotecnico.di

import android.content.Context
import androidx.room.Room
import com.gesnnova.serviciotecnico.data.local.FirmaDao
import com.gesnnova.serviciotecnico.data.local.FotoDao
import com.gesnnova.serviciotecnico.data.local.ServicioDao
import com.gesnnova.serviciotecnico.data.local.ServitecDatabase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule{

    @Provides
    @Singleton
    fun proveerBaseDeDatos(@ApplicationContext context: Context): ServitecDatabase {

        return Room.databaseBuilder(context, ServitecDatabase::class.java, "servitec.db")
             .fallbackToDestructiveMigration()
             .build()
    }

    @Provides
    @Singleton
    fun proveerServicioDao(db: ServitecDatabase): ServicioDao{
        return db.servicioDao()
    }

    @Provides
    fun proveerFirmaDao(db: ServitecDatabase): FirmaDao = db.firmaDao()

    @Provides
    fun proveerFotoDao(db: ServitecDatabase): FotoDao = db.fotoDao()

}
