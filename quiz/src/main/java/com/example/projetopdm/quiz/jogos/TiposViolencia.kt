package com.example.projetopdm.quiz.jogos

import androidx.annotation.DrawableRes
import com.example.projetopdm.quiz.R

/**
 * Conteúdo do ecrã "Tipos de violência".
 * Textos escritos para o projeto a partir de: Ordem dos Psicólogos Portugueses,
 * CIG, APAV e Women's Aid.
 */
data class TipoViolencia(
    val titulo: String,
    val descricao: String,
    val exemplos: List<String>,
    @DrawableRes val imagem: Int,
    /** Descrição da ilustração para o leitor de ecrã (TalkBack). */
    val descricaoImagem: String
)

object TiposViolencia {

    val todos: List<TipoViolencia> = listOf(
        TipoViolencia(
            "Violência psicológica",
            "Palavras e atitudes que magoam, assustam ou fazem a pessoa sentir que não tem valor.",
            listOf(
                "Insultar, humilhar ou gozar, mesmo à frente de outras pessoas",
                "Culpar a pessoa por tudo o que corre mal",
                "Fazê-la duvidar do que viu, ouviu ou sentiu (manipulação)",
                "Ameaçar tirar-lhe os filhos ou algo importante"
            ),
            R.drawable.ilustr_tipo_psicologica,
            "A Ana triste; um balão com um raio representa palavras que magoam."
        ),
        TipoViolencia(
            "Controlo e isolamento",
            "Limitar a liberdade da pessoa e afastá-la de quem a pode apoiar.",
            listOf(
                "Afastá-la dos amigos e da família",
                "Decidir onde pode ir e com quem",
                "Exigir saber sempre onde está",
                "Ciúmes constantes e acusações de traição sem motivo"
            ),
            R.drawable.ilustr_tipo_controlo,
            "A Ana preocupada; um balão com um marcador de localização representa ser vigiada."
        ),
        TipoViolencia(
            "Violência digital",
            "Usar o telemóvel, a internet ou as redes sociais para controlar ou humilhar.",
            listOf(
                "Ver o telemóvel sem autorização ou exigir as palavras-passe",
                "Controlar as redes sociais e com quem a pessoa fala",
                "Usar a localização do telemóvel para a vigiar",
                "Enviar mensagens insistentes ou ameaçadoras"
            ),
            R.drawable.ilustr_tipo_digital,
            "A Ana preocupada; um balão com um telemóvel e um olho representa o controlo do telemóvel."
        ),
        TipoViolencia(
            "Violência económica",
            "Controlar o dinheiro para tirar independência à pessoa e torná-la dependente.",
            listOf(
                "Controlar o salário, os cartões ou as contas",
                "Obrigar a pedir dinheiro e a justificar todos os gastos",
                "Impedir de trabalhar ou de estudar",
                "Fazer assinar documentos sem a pessoa perceber o que são"
            ),
            R.drawable.ilustr_tipo_economica,
            "A Ana triste; um balão com moedas a serem levadas representa o controlo do dinheiro."
        ),
        TipoViolencia(
            "Violência física",
            "Qualquer agressão ao corpo, mesmo que aconteça uma só vez ou não deixe marcas.",
            listOf(
                "Empurrar, dar bofetadas, murros ou pontapés",
                "Apertar o pescoço ou tentar estrangular",
                "Atirar objetos ou partir coisas para intimidar",
                "Impedir de ir ao médico depois de uma agressão"
            ),
            R.drawable.ilustr_tipo_fisica,
            "A Ana com medo; um balão com um sinal de alerta."
        ),
        TipoViolencia(
            "Violência sexual",
            "Qualquer ato sexual sem consentimento, mesmo dentro de uma relação ou de um casamento.",
            listOf(
                "Pressionar ou obrigar a ter relações sexuais",
                "Forçar práticas com que a pessoa não se sente confortável",
                "Partilhar imagens íntimas sem autorização",
                "Decidir pela pessoa sobre contraceção, gravidez ou aborto"
            ),
            R.drawable.ilustr_tipo_sexual,
            "A Ana séria; um balão com uma cruz representa dizer não."
        ),
        TipoViolencia(
            "Perseguição",
            "Seguir, vigiar ou contactar alguém de forma insistente, muitas vezes depois de uma separação. É crime.",
            listOf(
                "Seguir a pessoa ou aparecer onde ela está sem avisar",
                "Esperar à porta de casa ou do trabalho",
                "Telefonar ou enviar mensagens sem parar",
                "Contactar amigos e familiares para saber dela"
            ),
            R.drawable.ilustr_tipo_perseguicao,
            "A Ana preocupada olha para trás; há pegadas atrás dela."
        )
    )
}
