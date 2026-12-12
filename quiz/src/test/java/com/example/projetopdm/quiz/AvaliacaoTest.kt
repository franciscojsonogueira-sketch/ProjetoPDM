package com.example.projetopdm.quiz

import com.example.projetopdm.quiz.jogos.BancoJogos
import com.example.projetopdm.quiz.jogos.TipoJogo
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AvaliacaoTest {

    @Test
    fun estrutura_12nucleo_10risco() {
        assertEquals(12, BancoPerguntas.doGrupo(Grupo.NUCLEO).size)
        assertEquals(10, BancoPerguntas.doGrupo(Grupo.RISCO).size)
    }

    @Test
    fun nucleo_tem3PorTipoDeViolencia() {
        val porCategoria = BancoPerguntas.doGrupo(Grupo.NUCLEO).groupBy { it.categoria }
        listOf(Categoria.PSICOLOGICA, Categoria.ECONOMICA, Categoria.FISICA, Categoria.SEXUAL).forEach {
            assertEquals(3, porCategoria[it]?.size)
        }
    }

    @Test
    fun parteRisco_soComPeloMenosUmSim() {
        assertFalse(Avaliacao.mostrarParteRisco(intArrayOf(Resposta.NAO, Resposta.NAO_SEI), 2))
        assertTrue(Avaliacao.mostrarParteRisco(intArrayOf(Resposta.NAO, Resposta.SIM), 2))
    }

    @Test
    fun simNumaFraseCritica_daPerigo() {
        val perguntas = listOf(BancoPerguntas.porId("PSI1"), BancoPerguntas.porId("RIS7"))
        val r = Avaliacao.calcular(perguntas, intArrayOf(Resposta.NAO, Resposta.SIM))
        assertTrue(r.perigoCritico)
        assertEquals(0, r.totalSinais)
        assertEquals(1, r.fatoresRisco)
    }

    @Test
    fun contaSinais_eFaltaDeApoio() {
        val perguntas = listOf(
            BancoPerguntas.porId("PSI1"), BancoPerguntas.porId("PSI2"),
            BancoPerguntas.porId("ECO1"), BancoPerguntas.porId("RIS10")
        )
        val r = Avaliacao.calcular(
            perguntas,
            intArrayOf(Resposta.SIM, Resposta.NAO_SEI, Resposta.SIM, Resposta.NAO)
        )
        assertEquals(2, r.totalSinais)
        assertEquals(listOf("PSI1", "ECO1"), r.sinais.map { it.id })
        assertEquals(0, r.fatoresRisco) // a rede de apoio não soma risco
        assertTrue(r.semApoio)
        assertFalse(r.perigoCritico)
    }

    @Test
    fun jogos_cadaPerguntaTemUmaRespostaCerta() {
        (BancoJogos.mitos + BancoJogos.ajudar).forEach { p ->
            assertEquals(p.id, 1, p.opcoes.count { it.correta })
        }
        assertEquals(10, BancoJogos.novaPartida(TipoJogo.MITOS).size)
        assertEquals(5, BancoJogos.novaPartida(TipoJogo.AJUDAR).size)
    }
}
