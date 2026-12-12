package com.example.projetopdm.quiz.jogos

import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import com.example.projetopdm.quiz.R
import com.example.projetopdm.quiz.aplicarInsets
import com.example.projetopdm.quiz.ativarAbrirFechar
import com.example.projetopdm.quiz.ativarBotaoVoltar
import com.example.projetopdm.quiz.ativarSairRapido

/** "Aprender": tipos de violência e jogos, para quem quer reconhecer os sinais e ajudar. */
class AprenderActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_aprender)
        aplicarInsets(findViewById(R.id.main))
        ativarBotaoVoltar(this)
        ativarSairRapido(this)

        // "O que é a violência doméstica?": fechado, abre ao tocar
        ativarAbrirFechar(this, findViewById(R.id.cabecalhoDefinicao), findViewById(R.id.tvDefinicao), findViewById(R.id.ivSetaDefinicao))

        findViewById<View>(R.id.btnTipos).setOnClickListener {
            startActivity(Intent(this, TiposViolenciaActivity::class.java))
        }
        findViewById<View>(R.id.btnMitos).setOnClickListener {
            abrirJogo(TipoJogo.MITOS)
        }
        findViewById<View>(R.id.btnAjudar).setOnClickListener {
            abrirJogo(TipoJogo.AJUDAR)
        }
    }

    /** Abre o ecrã do jogo e diz-lhe qual dos dois jogos é. */
    private fun abrirJogo(tipo: TipoJogo) {
        val intent = Intent(this, JogoActivity::class.java)
        intent.putExtra(JogoActivity.EXTRA_TIPO, tipo.name)
        startActivity(intent)
    }
}
