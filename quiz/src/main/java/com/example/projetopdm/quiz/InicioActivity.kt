package com.example.projetopdm.quiz

import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.example.projetopdm.quiz.jogos.AprenderActivity

/**
 * Ecrã inicial da app (é o único ícone): engrenagem no topo (abre as Definições) e uma lista
 * com "Está tudo bem?", "Aprender", "Mensagem rápida" (SOS) e "Onde pedir ajuda".
 */
class InicioActivity : AppCompatActivity() {

    companion object {
        // Ação usada pelo atalho "Mensagem rápida" (res/xml/atalhos_quiz.xml)
        const val ACAO_MENSAGEM_RAPIDA = "com.example.projetopdm.MENSAGEM_RAPIDA"

        // Só guardamos se a pergunta de boas-vindas já foi mostrada (nada de pessoal)
        private const val PREFERENCIAS = "quiz_prefs"
        private const val BOAS_VINDAS_MOSTRADAS = "boas_vindas_mostradas"
    }

    // Ponto de onde se pedem as autorizações (SMS e localização) e se recebe a resposta.
    // As Definições já as pedem; isto é só para o caso de terem sido recusadas.
    private var abrirSosNoFim = false
    private val pedidoPermissoes =
        registerForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) {
            depoisDoPedidoDePermissoes(this, abrirSosNoFim)
            atualizarDica()
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_inicio)
        aplicarInsets(findViewById(R.id.main))
        ativarSairRapido(this)

        findViewById<View>(R.id.btnComoFunciona).setOnClickListener {
            startActivity(Intent(this, ComoFuncionaActivity::class.java))
        }
        findViewById<View>(R.id.btnDefinicoes).setOnClickListener {
            abrirDefinicoes(this)
        }
        findViewById<View>(R.id.cardQuiz).setOnClickListener {
            startActivity(Intent(this, QuizInicioActivity::class.java))
        }
        findViewById<View>(R.id.cardAprender).setOnClickListener {
            startActivity(Intent(this, AprenderActivity::class.java))
        }
        findViewById<View>(R.id.cardMensagem).setOnClickListener {
            abrirSosNoFim = true
            abrirSosOuAvisar(this, pedidoPermissoes)
        }
        findViewById<View>(R.id.btnOndeAjuda).setOnClickListener {
            startActivity(Intent(this, AjudaActivity::class.java))
        }

        // Se a app foi aberta pelo atalho "Mensagem rápida", vai logo para o SOS
        if (intent.action == ACAO_MENSAGEM_RAPIDA) {
            abrirSosNoFim = true
            abrirSosOuAvisar(this, pedidoPermissoes)
        } else {
            mostrarBoasVindasNaPrimeiraVez()
        }
    }

    // Corre sempre que o ecrã volta a aparecer (por exemplo, ao sair das Definições)
    override fun onResume() {
        super.onResume()
        atualizarDica()
    }

    /**
     * Na primeira vez que a app abre, pergunta se a pessoa quer ver como funciona.
     * Seja qual for a resposta, não volta a aparecer (o "i" fica sempre disponível).
     */
    private fun mostrarBoasVindasNaPrimeiraVez() {
        val preferencias = getSharedPreferences(PREFERENCIAS, MODE_PRIVATE)
        val jaMostrou = preferencias.getBoolean(BOAS_VINDAS_MOSTRADAS, false)
        if (jaMostrou) {
            return
        }
        preferencias.edit().putBoolean(BOAS_VINDAS_MOSTRADAS, true).apply()

        MaterialAlertDialogBuilder(this)
            .setTitle(R.string.boas_vindas_titulo)
            .setMessage(R.string.boas_vindas_texto)
            .setPositiveButton(R.string.ver_como_funciona) { _, _ ->
                startActivity(Intent(this, ComoFuncionaActivity::class.java))
            }
            .setNegativeButton(R.string.agora_nao, null)
            .show()
    }

    /** A dica "Começa por aqui" fica visível até a mensagem rápida estar pronta. */
    private fun atualizarDica() {
        val layoutDica = findViewById<View>(R.id.layoutDica)
        if (mensagemRapidaPronta(this)) {
            layoutDica.visibility = View.GONE
        } else {
            layoutDica.visibility = View.VISIBLE
        }
    }
}
