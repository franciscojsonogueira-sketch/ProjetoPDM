package com.example.projetopdm.quiz.jogos

import androidx.annotation.DrawableRes
import com.example.projetopdm.quiz.R

/**
 * Conteúdo dos jogos da zona "Aprender".
 * Aqui o sorteio faz sentido: cada partida escolhe algumas perguntas ao acaso,
 * para a pessoa voltar e encontrar coisas novas.
 */

enum class TipoJogo(val titulo: String, val porPartida: Int) {
    MITOS("Mito ou Facto?", 10),
    AJUDAR("Como ajudarias?", 5)
}

data class Opcao(val texto: String, val correta: Boolean, val feedback: String)

data class PerguntaJogo(
    val id: String,
    val enunciado: String,
    val opcoes: List<Opcao>,
    /** Fonte mostrada no feedback; vazio = não mostra a linha "Fonte". */
    val fonte: String,
    /** Ilustração mostrada depois de responder (mostra a boa atitude). null = Sofia contente/surpreendida. */
    @DrawableRes val imagem: Int? = null,
    /** Descrição da ilustração para o leitor de ecrã (TalkBack). */
    val descricaoImagem: String? = null
)

object BancoJogos {

    private fun mito(id: String, frase: String, eFacto: Boolean, explicacao: String, fonte: String) =
        PerguntaJogo(
            id, frase,
            listOf(
                Opcao("Mito", !eFacto, explicacao),
                Opcao("Facto", eFacto, explicacao)
            ),
            fonte
        )

    // ===================== MITO OU FACTO (15) =====================
    val mitos: List<PerguntaJogo> = listOf(
        mito("M1", "A violência doméstica acontece porque o agressor perde o controlo quando está zangado.", false,
            "A violência é uma escolha. O agressor usa-a para controlar a vítima, não por perder o controlo.",
            ""),
        mito("M2", "Se a vítima não provocasse, não havia violência.", false,
            "Ninguém pede para ser agredido. A responsabilidade é sempre de quem agride.",
            ""),
        mito("M3", "A violência doméstica só acontece em famílias pobres.", false,
            "Acontece em todos os níveis socioeconómicos.",
            ""),
        mito("M4", "A violência psicológica é menos grave do que a física.", false,
            "A violência psicológica não é uma forma menor de violência. Para uma relação ser abusiva não é preciso haver agressões físicas.",
            "Ordem dos Psicólogos Portugueses"),
        mito("M5", "Os homens também podem ser vítimas de violência doméstica.", true,
            "Em três anos, a APAV apoiou mais de dez mil homens vítimas de crime, a maioria por violência doméstica. Muitos não pedem ajuda por vergonha.",
            "APAV"),
        mito("M6", "Entre marido e mulher não se mete a colher.", false,
            "A violência doméstica é crime público: qualquer pessoa pode denunciar, e o processo avança mesmo sem queixa da vítima. Não é um assunto privado.",
            "Código Penal, artigo 152.º"),
        mito("M7", "Se fosse assim tão mau, a vítima ia-se embora.", false,
            "Sair é difícil: medo, dependência financeira, filhos, vergonha e esperança de que o agressor mude. Em média passam 2 a 6 anos entre o primeiro episódio e o pedido de ajuda.",
            "APAV e Women's Aid"),
        mito("M8", "Controlar o dinheiro do/a parceiro/a pode ser uma forma de violência.", true,
            "Chama-se violência económica: tira independência à vítima e torna mais difícil sair da relação.",
            "Ordem dos Psicólogos Portugueses"),
        mito("M9", "Ver o telemóvel do/a parceiro/a sem autorização é só uma prova de amor.", false,
            "Controlar o telemóvel, as contas ou as palavras-passe é controlo, uma forma de violência psicológica.",
            "Ordem dos Psicólogos Portugueses"),
        mito("M10", "Obrigar o/a parceiro/a a ter relações sexuais é violência, mesmo dentro do casamento.", true,
            "Qualquer ato sexual sem consentimento é violência sexual, seja qual for a relação.",
            "Ordem dos Psicólogos Portugueses"),
        mito("M11", "As crianças que assistem à violência em casa também são vítimas.", true,
            "Mesmo sem serem agredidas, sofrem as consequências. A lei portuguesa reconhece-as como vítimas.",
            "CIG / Lei n.º 57/2021"),
        mito("M12", "Depois de o agressor pedir desculpa, a violência costuma parar.", false,
            "É comum o ciclo repetir-se: tensão, agressão, arrependimento, e tudo recomeça. A escalada pode ser muito rápida.",
            "APAV"),
        mito("M13", "Partilhar fotografias íntimas do/a parceiro/a sem autorização é uma forma de violência.", true,
            "É violência sexual, mesmo que as fotografias tenham sido tiradas com consentimento.",
            "Ordem dos Psicólogos Portugueses"),
        mito("M14", "Ter muitos ciúmes é sempre sinal de amor.", false,
            "Ciúmes excessivos e acusações constantes são muitas vezes usados para controlar e isolar a vítima.",
            "CM Cascais – \"Viva sem medo\""),
        mito("M15", "A linha 800 202 148 também pode ser usada por quem conhece uma vítima.", true,
            "A linha é gratuita, anónima e confidencial, funciona 24 horas por dia e atende também quem tem conhecimento de uma situação de violência.",
            "CIG")
    )

    // ===================== COMO AJUDARIAS? (10) =====================
    val ajudar: List<PerguntaJogo> = listOf(
        PerguntaJogo("H1",
            "A tua amiga conta-te que o marido controla todo o dinheiro dela. O que dizes?",
            listOf(
                Opcao("\"Se fosse a ti, deixava-o já.\"", false,
                    "Pressionar a sair raramente ajuda. Há barreiras financeiras e emocionais que ela tem de ultrapassar ao seu ritmo."),
                Opcao("\"Obrigado/a por me contares. Acredito em ti e estou aqui quando precisares.\"", true,
                    "Ouvir, acreditar e mostrar disponibilidade é o mais importante. Contar exigiu coragem."),
                Opcao("\"Tens a certeza? Ele parece tão simpático.\"", false,
                    "Duvidar pode fazer a pessoa fechar-se. Muitos agressores parecem simpáticos para quem está de fora.")
            ), "Women's Aid",
            R.drawable.ilustr_h1, "A Ana conta à Sofia um problema com dinheiro; a Sofia ouve com atenção."),
        PerguntaJogo("H2",
            "Uma colega aparece muitas vezes com nódoas negras e diz sempre que caiu. O que fazes?",
            listOf(
                Opcao("Pergunto-lhe à frente dos outros colegas o que se passa.", false,
                    "Expor a pessoa pode envergonhá-la e até pô-la em risco."),
                Opcao("Não faço nada, não é da minha conta.", false,
                    "A violência doméstica é crime público. O silêncio de quem está à volta protege o agressor."),
                Opcao("Procuro um momento a sós, digo que reparei e que estou disponível se ela quiser falar.", true,
                    "Mostrar que reparaste, num momento calmo e seguro, abre a porta sem pressionar.")
            ), "NHS e Women's Aid",
            R.drawable.ilustr_h2, "A Sofia repara que a colega Ana não parece bem e pergunta-lhe, a sós, se está tudo bem."),
        PerguntaJogo("H3",
            "Ouves gritos e pancadas no apartamento ao lado e parece que alguém está em perigo. O que fazes?",
            listOf(
                Opcao("Ligo para o 112.", true,
                    "Se alguém parece estar em perigo imediato, chama a polícia."),
                Opcao("Bato à porta e confronto o agressor.", false,
                    "Confrontar o agressor pode pôr-te em perigo e fazer a violência aumentar."),
                Opcao("Espero para ver se volta a acontecer.", false,
                    "Em perigo imediato não se espera: liga 112.")
            ), "Women's Aid",
            R.drawable.ilustr_h3, "A Sofia ouve barulho do outro lado da parede e liga para o 112."),
        PerguntaJogo("H4",
            "Um amigo conta-te que a namorada o humilha e controla tudo o que ele faz. O que dizes?",
            listOf(
                Opcao("\"És homem, tens de te impor.\"", false,
                    "Os homens também são vítimas, e frases destas aumentam a vergonha e o silêncio."),
                Opcao("\"Isso não é normal e não mereces. Queres que procuremos ajuda juntos?\"", true,
                    "Validar o que ele sente e oferecer apoio prático, sem decidir por ele."),
                Opcao("\"Isso são ciúmes, passa.\"", false,
                    "Desvalorizar faz a pessoa sentir que não vale a pena pedir ajuda.")
            ), "Women's Aid e APAV",
            R.drawable.ilustr_h4, "O Rui conta à Sofia que se sente controlado; a Sofia mostra-lhe apoio."),
        PerguntaJogo("H5",
            "A tua amiga decidiu voltar para o parceiro que a agredia. O que fazes?",
            listOf(
                Opcao("Deixo de lhe falar. Já a avisei.", false,
                    "O isolamento é comum nas vítimas. Cortar o contacto deixa-a ainda mais sozinha."),
                Opcao("Digo-lhe que, se acontecer outra vez, a culpa é dela.", false,
                    "A culpa nunca é da vítima."),
                Opcao("Respeito a decisão, mantenho o contacto e lembro que continuo disponível.", true,
                    "Não julgar e manter a comunicação aberta, se for seguro, é das coisas mais úteis que podes fazer.")
            ), "Women's Aid",
            R.drawable.ilustr_h5, "A Sofia mantém o contacto com a Ana e mostra que continua disponível."),
        PerguntaJogo("H6",
            "Estás com muita raiva do agressor da tua prima. O que fazes?",
            listOf(
                Opcao("Vou falar com ele e digo-lhe umas verdades.", false,
                    "Se o agressor souber que alguém está a ajudar, a violência pode aumentar."),
                Opcao("Não o confronto. Apoio a minha prima e falo-lhe da linha 800 202 148.", true,
                    "Apoiar a vítima e indicar ajuda especializada é mais seguro do que confrontar o agressor."),
                Opcao("Publico nas redes sociais o que ele fez.", false,
                    "Expor a situação sem o consentimento da vítima pode pô-la em perigo e tirar-lhe o controlo da decisão.")
            ), "Women's Aid",
            R.drawable.ilustr_h6, "A Sofia, em vez de confrontar o agressor, fala à prima Ana da linha de apoio."),
        PerguntaJogo("H7",
            "A tua amiga quer apresentar queixa, mas tem medo de ir sozinha à polícia. O que fazes?",
            listOf(
                Opcao("Ofereço-me para ir com ela.", true,
                    "Apoio prático, como acompanhar à polícia ou ao médico, pode fazer toda a diferença."),
                Opcao("Digo-lhe que não vale a pena, que nada vai mudar.", false,
                    "Desencorajar pode fazê-la desistir de pedir ajuda."),
                Opcao("Vou eu apresentar queixa por ela, sem lhe dizer nada.", false,
                    "Qualquer pessoa pode denunciar, mas fazê-lo nas costas dela pode pô-la em risco e quebrar a confiança. Fora de perigo imediato, fala primeiro com ela.")
            ), "Women's Aid",
            R.drawable.ilustr_h7, "A Sofia acompanha a Ana a um serviço de apoio."),
        PerguntaJogo("H8",
            "A tua amiga pergunta-te se está a exagerar: \"Ele só vê o meu telemóvel todos os dias.\" O que dizes?",
            listOf(
                Opcao("\"É normal, todos os casais fazem isso.\"", false,
                    "Controlar o telemóvel não é normal: é uma forma de controlo."),
                Opcao("\"Muda a palavra-passe e pronto.\"", false,
                    "Não resolve o controlo, e pode provocar uma reação do parceiro."),
                Opcao("\"Não estás a exagerar. Controlar o telemóvel é uma forma de violência, e o que sentes é válido.\"", true,
                    "Validar o que ela sente ajuda-a a confiar na própria perceção.")
            ), "Ordem dos Psicólogos Portugueses e Women's Aid",
            R.drawable.ilustr_h8, "A Ana pergunta se é normal o parceiro ver o telemóvel dela; a Sofia responde que não."),
        PerguntaJogo("H9",
            "Alguém te conta que está a sofrer violência, mas pede-te segredo. O que fazes?",
            listOf(
                Opcao("Conto logo à família dela.", false,
                    "Pode pô-la em risco e quebrar a confiança que depositou em ti."),
                Opcao("Respeito, mas digo-lhe que existe a linha 800 202 148 (gratuita e anónima) e que, se estiver em perigo, ligo 112.", true,
                    "Respeitas a confiança dela e deixas claro onde pode encontrar ajuda e o que farás em caso de perigo."),
                Opcao("Prometo nunca mais tocar no assunto.", false,
                    "É importante manter a porta aberta. Ela pode precisar de voltar a falar contigo.")
            ), "Women's Aid e CIG",
            R.drawable.ilustr_h9, "A Ana pede segredo à Sofia; a Sofia indica-lhe onde encontrar ajuda."),
        PerguntaJogo("H10",
            "Ajudar uma amiga nesta situação está a deixar-te esgotado/a. O que fazes?",
            listOf(
                Opcao("Afasto-me sem explicar.", false,
                    "Desaparecer sem explicação pode deixá-la mais isolada."),
                Opcao("Cuido também de mim e peço conselho à linha 800 202 148, que também atende quem conhece uma vítima.", true,
                    "Cuidar de ti ajuda-te a continuar a apoiar, e não tens de saber tudo sozinho/a."),
                Opcao("Escondo o que sinto e aguento.", false,
                    "Ajudar é exigente. Ignorar o teu próprio cansaço não ajuda nenhum dos dois.")
            ), "Women's Aid e CIG",
            R.drawable.ilustr_h10, "A Sofia está cansada e lembra-se de cuidar também de si.")
    )

    /** Escolhe ao acaso as perguntas de uma partida (10 mitos ou 5 cenários). */
    fun novaPartida(tipo: TipoJogo): List<PerguntaJogo> {
        val todas: List<PerguntaJogo>
        if (tipo == TipoJogo.MITOS) {
            todas = mitos
        } else {
            todas = ajudar
        }
        return todas.shuffled().take(tipo.porPartida)
    }
}
