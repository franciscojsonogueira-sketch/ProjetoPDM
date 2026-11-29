package com.example.projetopdm.database

import androidx.room.Database
import androidx.room.RoomDatabase
import android.content.Context
import androidx.room.Room

//definir a base de dados
@Database(
    entities = [Contacto::class],
    version = 1,
    exportSchema = false
)

abstract class AppDatabase : RoomDatabase(){

    abstract fun contactoDao(): ContactosDAO //disponibiliza Dao dos contactos

    //criar e reutilizar a instância da base de dados
    companion object{ // permite usar AppDatabase.getDatabase(this)
        @Volatile //garantir que quando um thread altera a instancia as outras conseguem observar o valor atualizado
        private  var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase{
            // se a instancia existe a funcao termina, se nao executa o que esta na direita
            return INSTANCE ?: synchronized(this){ // impede 2 threads de executar o bloco simultaneamente
                // criar instancia
                INSTANCE ?: Room.databaseBuilder(context.applicationContext, AppDatabase::class.java, "projeto_pdm_db")
                    .build().also{
                        INSTANCE = it // guarda a instancia devolvida
                    }
            }
        }
    }

}