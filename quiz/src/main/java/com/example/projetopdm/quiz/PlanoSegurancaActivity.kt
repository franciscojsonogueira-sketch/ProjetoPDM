package com.example.projetopdm.quiz

import android.os.Bundle
import android.text.Html
import android.view.View
import android.view.WindowManager
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity

/**
 * "Plano de segurança": um cartão por situação, que abre e fecha ao tocar.
 * Nada é guardado (não há caixas para marcar), para não deixar rasto no telemóvel.
 */
class PlanoSegurancaActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Conteúdo sensível: bloquear capturas de ecrã e esconder o ecrã nas apps recentes
        window.setFlags(WindowManager.LayoutParams.FLAG_SECURE, WindowManager.LayoutParams.FLAG_SECURE)
        enableEdgeToEdge()
        setContentView(R.layout.activity_plano_seguranca)
        aplicarInsets(findViewById(R.id.main))
        ativarBotaoVoltar(this)
        ativarSairRapido(this)

        // Para cada parte do plano, cria um cartão (item_plano.xml) e junta-o à lista
        val lista = findViewById<LinearLayout>(R.id.listaPlano)
        for (parte in PlanoSeguranca.partes) {
            val item = layoutInflater.inflate(R.layout.item_plano, lista, false)

            val icone = item.findViewById<ImageView>(R.id.ivPlanoIcone)
            icone.setImageResource(parte.icone)
            icone.setBackgroundResource(parte.fundoIcone)
            icone.setColorFilter(getColor(parte.cor))

            item.findViewById<TextView>(R.id.tvPlanoTitulo).text = parte.titulo

            // Junta os pontos num só texto, um por linha, com "•" no início (<b> fica a negrito)
            var texto = ""
            for (ponto in parte.pontos) {
                texto += "• " + ponto + "<br>"
            }
            val pontos = item.findViewById<TextView>(R.id.tvPlanoPontos)
            pontos.text = Html.fromHtml(texto.removeSuffix("<br>"), Html.FROM_HTML_MODE_COMPACT)

            // Tocar no cabeçalho abre ou fecha o cartão
            ativarAbrirFechar(this, item.findViewById(R.id.cabecalhoPlano), pontos, item.findViewById(R.id.ivPlanoSeta))

            lista.addView(item)
        }
    }
}
