package com.example.projetopdm.quiz

import androidx.annotation.ColorRes
import androidx.annotation.DrawableRes

/**
 * Conteúdo do ecrã "Plano de segurança".
 * Textos escritos para o projeto a partir do guia da CIG
 * «Como aumentar a minha segurança: planos de segurança pessoal».
 * Nos pontos, <b>...</b> fica a negrito.
 */
data class ParteDoPlano(
    val titulo: String,
    @DrawableRes val icone: Int,
    @DrawableRes val fundoIcone: Int,
    @ColorRes val cor: Int,
    val pontos: List<String>
)

object PlanoSeguranca {

    val partes: List<ParteDoPlano> = listOf(
        ParteDoPlano(
            "Em casa",
            R.drawable.ic_casa, R.drawable.bg_icone_verde, R.color.quiz_verde,
            listOf(
                "Repara nos <b>sinais</b> de que a tensão está a aumentar.",
                "Numa discussão, fica numa divisão <b>com saída</b>. Evita a cozinha, onde há objetos perigosos.",
                "Tem o <b>telemóvel carregado</b> e à mão.",
                "Combina uma <b>palavra-código</b> com alguém de confiança, para pedires ajuda sem ninguém perceber.",
                "Se confias nos vizinhos, pede-lhes que <b>liguem 112</b> se ouvirem barulho."
            )
        ),
        ParteDoPlano(
            "Durante uma agressão",
            R.drawable.ic_alerta, R.drawable.bg_icone_perigo, R.color.quiz_perigo_texto,
            listOf(
                "Se puderes, <b>não enfrentes</b>: o mais importante é ficares em segurança.",
                "<b>Liga 112</b> ou pede a alguém que ligue.",
                "Protege a <b>cabeça</b> e o peito.",
                "Mantém os <b>filhos afastados</b> da discussão."
            )
        ),
        ParteDoPlano(
            "Depois de uma agressão",
            R.drawable.ic_cruz, R.drawable.bg_icone_lilas, R.color.quiz_lilas,
            listOf(
                "Vai ao <b>médico ou às urgências</b>, mesmo sem marcas visíveis: o relatório pode servir de <b>prova</b>.",
                "Podes <b>apresentar queixa</b> na PSP, na GNR ou no Ministério Público. A violência doméstica é <b>crime público</b>: qualquer pessoa pode denunciar.",
                "Procura um <b>sítio seguro</b> e fala com uma linha de apoio."
            )
        ),
        ParteDoPlano(
            "Preparar a saída",
            R.drawable.ic_porta, R.drawable.bg_icone_ambar, R.color.quiz_ambar,
            listOf(
                "Mantém o plano <b>em segredo</b>. Conta só a quem confias.",
                "Escolhe um <b>momento calmo</b> para sair.",
                "Pensa num sítio para onde ir que o agressor <b>não adivinhe</b>.",
                "Se não tens para onde ir, liga <b>144</b> (emergência social, 24 horas)."
            )
        ),
        ParteDoPlano(
            "O que levar",
            R.drawable.ic_mala, R.drawable.bg_icone_coral, R.color.quiz_coral,
            listOf(
                "Prepara um saco e guarda-o num <b>sítio seguro</b>, por exemplo em casa de alguém de confiança.",
                "<b>Documentos</b>: cartão de cidadão, cartão de saúde, carta de condução. Também os dos filhos.",
                "<b>Dinheiro</b>, cartões bancários e <b>chaves</b>.",
                "<b>Medicação</b> e receitas.",
                "Telemóvel e <b>carregador</b>.",
                "Relatórios médicos e mensagens ou ameaças que possam servir de <b>prova</b>."
            )
        ),
        ParteDoPlano(
            "Depois de sair",
            R.drawable.ic_chave, R.drawable.bg_icone_verde, R.color.quiz_verde,
            listOf(
                "Pensa em <b>mudar de número</b> de telemóvel.",
                "<b>Não partilhes</b> a nova morada, nem nas redes sociais.",
                "Cuidado com <b>cartões bancários conjuntos</b>: os movimentos podem mostrar onde estás.",
                "Diz à escola, por escrito, quem pode <b>ir buscar os filhos</b>.",
                "Atualiza ou apaga a <b>morada de referência</b> nas definições desta app.",
                "Se tiveres de encontrar o agressor, que seja num <b>sítio público</b>."
            )
        )
    )
}
