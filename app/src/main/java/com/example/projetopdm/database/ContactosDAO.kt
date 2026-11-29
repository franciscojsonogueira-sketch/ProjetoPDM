package com.example.projetopdm.database

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import androidx.room.Delete

@Dao
interface ContactosDAO { //interface obriga quem a implementa (room) a disponibilizar os metodos

    @Insert
    suspend fun inserir(contacto: Contacto)

    @Query("Select * From contactos")
    suspend fun obterTodos(): List<Contacto>

    @Update
    suspend fun atualizar(contacto: Contacto)

    @Delete
    suspend fun eliminar(contacto: Contacto)

}