package com.example.projetopdm.configuracoes

import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.projetopdm.R
import android.content.Intent
import android.widget.LinearLayout
import com.example.projetopdm.quiz.AjudaDiscretaActivity
import com.example.projetopdm.quiz.ativarBotaoVoltar
import com.example.projetopdm.quiz.ativarSairRapido

class SettingsActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_settings)

        // Seta "Voltar" e botão "Sair rápido" (funções do módulo quiz)
        ativarBotaoVoltar(this)
        ativarSairRapido(this)

        //---------------------------------------------------------------------------


        //Ligar Botoes

        val btnContactos = findViewById<LinearLayout>(R.id.btnContactos)
        val btnMensagem = findViewById<LinearLayout>(R.id.btnMensagem)
        val btnLocal = findViewById<LinearLayout>(R.id.btnLocal)
        val btnAjuda = findViewById<LinearLayout>(R.id.btnAjuda)

        btnContactos.setOnClickListener {
            val intent = Intent(this, ContactosActivity::class.java)
            startActivity(intent)
        }

        btnMensagem.setOnClickListener {
            val intent = Intent(this, MensagemActivity::class.java)
            startActivity(intent)
        }

        btnLocal.setOnClickListener {
            val intent = Intent(this, LocalReferenciaActivity::class.java)
            startActivity(intent)
        }

        // "Ajuda discreta": pré-visualização do SOS (ecrã do módulo quiz, não envia nada)
        btnAjuda.setOnClickListener {
            startActivity(Intent(this, AjudaDiscretaActivity::class.java))
        }


        //-----------------------------------------------------------------------------------------


    }
}