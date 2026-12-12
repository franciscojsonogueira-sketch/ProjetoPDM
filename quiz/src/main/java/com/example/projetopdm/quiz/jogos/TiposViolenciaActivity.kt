package com.example.projetopdm.quiz.jogos

import android.os.Bundle
import android.widget.Button
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import com.example.projetopdm.quiz.R
import com.example.projetopdm.quiz.aplicarInsets
import com.example.projetopdm.quiz.ativarAbrirFechar
import com.example.projetopdm.quiz.ativarBotaoVoltar
import com.example.projetopdm.quiz.ativarSairRapido
import com.example.projetopdm.quiz.ligarPara

/**
 * "Tipos de violência": um cartão por tipo, com miniatura e frase curta; os exemplos abrem ao tocar.
 * Abre a partir do ecrã "Quais são os sinais?" e do resultado do quiz.
 */
class TiposViolenciaActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_tipos_violencia)
        aplicarInsets(findViewById(R.id.main))
        ativarBotaoVoltar(this)
        ativarSairRapido(this)

        // Para cada tipo de violência, cria uma secção (item_tipo_violencia.xml) e junta-a à lista
        val lista = findViewById<LinearLayout>(R.id.listaTipos)
        for (tipo in TiposViolencia.todos) {
            val item = layoutInflater.inflate(R.layout.item_tipo_violencia, lista, false)

            val imagem = item.findViewById<ImageView>(R.id.ivTipo)
            imagem.setImageResource(tipo.imagem)
            imagem.contentDescription = tipo.descricaoImagem

            item.findViewById<TextView>(R.id.tvTipoTitulo).text = tipo.titulo
            item.findViewById<TextView>(R.id.tvTipoDescricao).text = tipo.descricao

            // Junta os exemplos num só texto, um por linha, com "•" no início
            var exemplos = ""
            for (exemplo in tipo.exemplos) {
                exemplos += "• " + exemplo + "\n"
            }
            val tvExemplos = item.findViewById<TextView>(R.id.tvTipoExemplos)
            tvExemplos.text = exemplos.trim()

            // Os exemplos ficam fechados; abrem ao tocar no cartão
            ativarAbrirFechar(this, item.findViewById(R.id.cabecalhoTipo), tvExemplos, item.findViewById(R.id.ivTipoSeta))

            lista.addView(item)
        }

        // "O ciclo da violência": também fechado
        ativarAbrirFechar(this, findViewById(R.id.cabecalhoCiclo), findViewById(R.id.tvCiclo), findViewById(R.id.ivSetaCiclo))

        findViewById<Button>(R.id.btnLigarLinha).setOnClickListener {
            ligarPara(this, "800202148")
        }
    }
}
