package com.example.projetopdm.quiz

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity

/**
 * Entrada do quiz "Está tudo bem?".
 * O quiz é para a própria pessoa (vítima) partilhar a sua experiência;
 * quem quer ajudar outra pessoa vai para a zona "Aprender" (jogos).
 */
class QuizInicioActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_quiz_inicio)
        aplicarInsets(findViewById(R.id.main))
        ativarBotaoVoltar(this)
        ativarSairRapido(this)

        findViewById<Button>(R.id.btnIniciar).setOnClickListener {
            startActivity(Intent(this, QuizActivity::class.java))
        }
    }
}
