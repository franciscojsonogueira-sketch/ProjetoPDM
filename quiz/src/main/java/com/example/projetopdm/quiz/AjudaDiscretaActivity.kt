package com.example.projetopdm.quiz

import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity

/**
 * "Ajuda discreta" (aberta nas Definições): pré-visualização do SOS.
 * Só mostra o layout com os passos e a dica; não envia nada.
 */
class AjudaDiscretaActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_ajuda_discreta)
        aplicarInsets(findViewById(R.id.main))
        ativarBotaoVoltar(this)
        ativarSairRapido(this)
    }
}
