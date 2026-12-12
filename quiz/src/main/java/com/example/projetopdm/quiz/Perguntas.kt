package com.example.projetopdm.quiz

import androidx.annotation.ColorRes

/**
 * Banco de frases da autoavaliação "Está tudo bem?".
 *
 * Fontes (frases reescritas a partir dos temas de cada fonte):
 *  - OPP: Checklist de violência – Ordem dos Psicólogos Portugueses
 *  - CMC: Folheto "Viva sem medo" – Câmara Municipal de Cascais
 *  - Profissional: entrevista a um técnico de apoio à vítima (fatores de risco)
 *
 * Estrutura do quiz (sempre igual, sem sorteio):
 *  - NUCLEO: 12 frases, 3 por tipo de violência, das mais leves às mais graves.
 *  - RISCO: 10 frases, só aparecem se houver pelo menos um "Sim" no núcleo.
 */

/** Tipos de violência. Cada um tem a sua cor na etiqueta que aparece por cima da pergunta. */
enum class Categoria(val nome: String, @ColorRes val corFundo: Int, @ColorRes val corTexto: Int) {
    PSICOLOGICA("Violência psicológica", R.color.quiz_lilas_fundo, R.color.quiz_lilas),
    ECONOMICA("Violência económica", R.color.quiz_ambar_fundo, R.color.quiz_ambar),
    FISICA("Violência física", R.color.quiz_coral_fundo, R.color.quiz_coral),
    SEXUAL("Violência sexual", R.color.quiz_rosa_fundo, R.color.quiz_rosa),
    RISCO("Fatores de risco", R.color.quiz_perigo, R.color.quiz_perigo_texto)
}

enum class Grupo { NUCLEO, RISCO }

data class Pergunta(
    val id: String,
    val grupo: Grupo,
    val categoria: Categoria,
    /** Frase na 1.ª pessoa, do ponto de vista da vítima. */
    val texto: String,
    /** Mostrada no resultado quando a resposta é "Sim". */
    val explicacao: String,
    val fonte: String,
    /** Se a resposta for "Sim", o resultado mostra logo o aviso de perigo. */
    val critica: Boolean = false,
    /** false = a frase não soma para os fatores de risco (ex.: rede de apoio). */
    val contaRisco: Boolean = true
)

object BancoPerguntas {

    val todas: List<Pergunta> = listOf(

        // ===================== NÚCLEO (12) =====================

        // --- Psicológica ---
        Pergunta("PSI1", Grupo.NUCLEO, Categoria.PSICOLOGICA,
            "O/a parceiro/a insulta-me, humilha-me ou culpa-me pelo que corre mal.",
            "Insultar, humilhar e culpabilizar é violência psicológica. Vai minando a autoestima e faz a vítima acreditar que merece o que lhe acontece.",
            "OPP + CMC"),
        Pergunta("PSI2", Grupo.NUCLEO, Categoria.PSICOLOGICA,
            "O/a parceiro/a tenta afastar-me dos meus amigos ou da minha família.",
            "Isolar a vítima é uma forma de controlo: quanto menos apoio tem à volta, mais difícil é pedir ajuda.",
            "OPP + CMC"),
        Pergunta("PSI3", Grupo.NUCLEO, Categoria.PSICOLOGICA,
            "O/a parceiro/a ameaça tirar-me os filhos ou algo importante para mim.",
            "Usar os filhos para ameaçar é violência psicológica. As crianças que vivem num contexto de violência doméstica também são vítimas, mesmo que não sejam agredidas.",
            "OPP + CMC"),

        // --- Económica ---
        Pergunta("ECO1", Grupo.NUCLEO, Categoria.ECONOMICA,
            "O/a parceiro/a controla o meu dinheiro, os meus cartões ou o meu salário.",
            "Controlar o dinheiro é violência económica: tira independência e torna mais difícil sair da relação.",
            "OPP + CMC"),
        Pergunta("ECO2", Grupo.NUCLEO, Categoria.ECONOMICA,
            "Tenho de pedir dinheiro ao/à parceiro/a e justificar tudo o que gasto.",
            "Ter de pedir autorização para gastar é uma forma de controlo económico.",
            "OPP"),
        Pergunta("ECO3", Grupo.NUCLEO, Categoria.ECONOMICA,
            "O/a parceiro/a impede-me de trabalhar, estudar ou ter o meu próprio dinheiro.",
            "Impedir alguém de trabalhar ou estudar cria dependência e é violência económica.",
            "OPP + CMC"),

        // --- Física ---
        Pergunta("FIS1", Grupo.NUCLEO, Categoria.FISICA,
            "Tenho medo de que o/a parceiro/a me magoe se eu discordar dele/a.",
            "Viver com medo da reação do/a parceiro/a é um sinal de alerta importante, mesmo que ainda não tenha havido agressões.",
            "OPP + CMC"),
        Pergunta("FIS2", Grupo.NUCLEO, Categoria.FISICA,
            "O/a parceiro/a já me agrediu (empurrões, bofetadas, murros) ou atirou objetos contra mim, mesmo sem acertar.",
            "Qualquer agressão física é violência, mesmo que tenha acontecido uma só vez ou não tenha deixado marcas.",
            "OPP"),
        Pergunta("FIS3", Grupo.NUCLEO, Categoria.FISICA,
            "Depois de ameaças ou agressões, o/a parceiro/a pede desculpa e promete mudar, mas volta a acontecer.",
            "Isto chama-se ciclo da violência: a tensão aumenta, há uma agressão, segue-se o arrependimento e tudo recomeça. Com o tempo, os episódios tendem a ser mais graves e mais frequentes.",
            "OPP"),

        // --- Sexual ---
        Pergunta("SEX1", Grupo.NUCLEO, Categoria.SEXUAL,
            "O/a parceiro/a pressiona-me para práticas sexuais com que não me sinto confortável.",
            "Pressionar alguém para práticas sexuais é violência sexual, mesmo dentro de uma relação ou de um casamento.",
            "OPP"),
        Pergunta("SEX2", Grupo.NUCLEO, Categoria.SEXUAL,
            "O/a parceiro/a já partilhou imagens íntimas minhas sem a minha autorização.",
            "Partilhar imagens íntimas sem consentimento é uma forma de violência sexual.",
            "OPP"),
        Pergunta("SEX3", Grupo.NUCLEO, Categoria.SEXUAL,
            "Já fui obrigado/a pelo/a parceiro/a a ter relações sexuais.",
            "Obrigar alguém a ter relações sexuais é violação, mesmo dentro de uma relação ou de um casamento.",
            "OPP + CMC"),

        // ===================== RISCO (8, ordem fixa) =====================

        Pergunta("RIS1", Grupo.RISCO, Categoria.RISCO,
            "No último mês, as situações tornaram-se mais frequentes ou mais graves.",
            "Quando a violência aumenta de frequência ou de intensidade, o risco é maior.",
            "Profissional"),
        Pergunta("RIS2", Grupo.RISCO, Categoria.RISCO,
            "Nos últimos 6 meses, tentei separar-me do/a parceiro/a ou disse que me queria separar.",
            "A separação é um dos momentos de maior risco. A linha 800 202 148 pode ajudar a planear uma saída em segurança.",
            "Profissional"),
        Pergunta("RIS3", Grupo.RISCO, Categoria.RISCO,
            "O/a parceiro/a persegue-me ou aparece onde estou sem avisar.",
            "Perseguir e vigiar alguém é crime e aumenta o risco.",
            "Profissional"),
        Pergunta("RIS4", Grupo.RISCO, Categoria.RISCO,
            "O/a parceiro/a consome álcool ou drogas, e a violência piora quando o faz.",
            "O consumo de álcool ou drogas pode agravar a violência, mas nunca a desculpa.",
            "Profissional"),
        Pergunta("RIS5", Grupo.RISCO, Categoria.RISCO,
            "O/a parceiro/a ameaça suicidar-se ou já tentou.",
            "Ameaçar suicidar-se pode ser usado para impedir a vítima de sair, e é também um fator de risco.",
            "Profissional"),
        Pergunta("RIS6", Grupo.RISCO, Categoria.RISCO,
            "O/a parceiro/a já foi violento/a com outras pessoas ou em relações anteriores.",
            "Um historial de violência aumenta o risco de a violência continuar.",
            "Profissional"),
        Pergunta("RIS7", Grupo.RISCO, Categoria.RISCO,
            "O/a parceiro/a já me tentou estrangular ou apertou-me o pescoço.",
            "Tentar estrangular é um dos sinais de maior perigo. É importante procurar ajuda o mais depressa possível.",
            "Profissional", critica = true),
        Pergunta("RIS8", Grupo.RISCO, Categoria.RISCO,
            "O/a parceiro/a já me ameaçou com uma arma (faca, arma de fogo ou outra).",
            "Ameaças com armas são um sinal de perigo elevado.",
            "Profissional", critica = true),
        Pergunta("RIS9", Grupo.RISCO, Categoria.RISCO,
            "O/a parceiro/a já ameaçou matar-me.",
            "Ameaças de morte devem ser sempre levadas a sério.",
            "Profissional", critica = true),
        Pergunta("RIS10", Grupo.RISCO, Categoria.RISCO,
            "Tenho pessoas de confiança ou alguma instituição a quem posso pedir ajuda.",
            "Ter pessoas de confiança por perto é uma proteção importante.",
            "Profissional", contaRisco = false)
    )

    fun porId(id: String): Pergunta = todas.first { it.id == id }

    /** Frases de um grupo, pela ordem do banco. */
    fun doGrupo(grupo: Grupo): List<Pergunta> = todas.filter { it.grupo == grupo }
}
