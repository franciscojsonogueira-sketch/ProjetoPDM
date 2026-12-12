package com.example.projetopdm.quiz

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class PlanoSegurancaTest {

    @Test
    fun seisPartes_cadaUmaComPeloMenosTresPontos() {
        assertEquals(6, PlanoSeguranca.partes.size)
        for (parte in PlanoSeguranca.partes) {
            assertTrue(parte.titulo, parte.pontos.size >= 3)
        }
    }

    @Test
    fun negritosBemFechados() {
        // Um <b> sem </b> deixava o resto do texto todo a negrito
        for (parte in PlanoSeguranca.partes) {
            for (ponto in parte.pontos) {
                assertEquals(ponto, ponto.split("<b>").size, ponto.split("</b>").size)
            }
        }
    }
}
