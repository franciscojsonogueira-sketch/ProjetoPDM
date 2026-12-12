package com.example.projetopdm.quiz

/** As respostas possíveis a cada pergunta. */
object Resposta {
    const val SEM_RESPOSTA = -1
    const val SIM = 0
    const val NAO = 1
    const val NAO_SEI = 2
}

/** O que o ecrã de resultado precisa de saber. */
data class Resultado(
    /** Perguntas a que a pessoa respondeu "Sim" (por ordem do quiz). */
    val sinais: List<Pergunta>,
    /** Quantos "Sim" houve nas perguntas sobre violência (sem contar as de risco). */
    val totalSinais: Int,
    /** Quantos "Sim" houve nas perguntas de risco. */
    val fatoresRisco: Int,
    /** true se houve "Sim" a estrangulamento, arma ou ameaça de morte. */
    val perigoCritico: Boolean,
    /** true se a pessoa disse que não tem ninguém a quem pedir ajuda. */
    val semApoio: Boolean
)

object Avaliacao {

    /** Conta as respostas e devolve o resultado do quiz. */
    fun calcular(perguntas: List<Pergunta>, respostas: IntArray): Resultado {
        val sinais = ArrayList<Pergunta>()
        var totalSinais = 0
        var fatoresRisco = 0
        var perigoCritico = false
        var semApoio = false

        for (i in perguntas.indices) {
            val pergunta = perguntas[i]
            val resposta = respostas[i]

            if (!pergunta.contaRisco) {
                // "Tenho pessoas de confiança...": responder "Não" quer dizer que falta apoio
                if (resposta == Resposta.NAO) {
                    semApoio = true
                }
            } else if (resposta == Resposta.SIM) {
                sinais.add(pergunta)

                if (pergunta.categoria == Categoria.RISCO) {
                    fatoresRisco++
                } else {
                    totalSinais++
                }

                if (pergunta.critica) {
                    perigoCritico = true
                }
            }
        }

        return Resultado(sinais, totalSinais, fatoresRisco, perigoCritico, semApoio)
    }

    /**
     * As perguntas de risco só aparecem se houver pelo menos um "Sim"
     * nas primeiras [quantas] perguntas. "Não sei" não conta.
     */
    fun mostrarParteRisco(respostas: IntArray, quantas: Int): Boolean {
        for (i in 0 until quantas) {
            if (respostas[i] == Resposta.SIM) {
                return true
            }
        }
        return false
    }
}
