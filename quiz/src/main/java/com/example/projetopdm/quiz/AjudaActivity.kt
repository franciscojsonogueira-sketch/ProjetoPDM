package com.example.projetopdm.quiz

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.View
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity

/**
 * "Onde pedir ajuda": o 112 em destaque, a mensagem rápida, o plano de segurança e as linhas de apoio.
 * Abre a partir do ecrã inicial. Tocar numa linha abre o telefone com o número já marcado.
 */
class AjudaActivity : AppCompatActivity() {

    // Pedido de autorizações (SMS e localização) para a mensagem rápida; depois de autorizar, abre-a
    private val pedidoPermissoes =
        registerForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) {
            depoisDoPedidoDePermissoes(this, true)
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_ajuda)
        aplicarInsets(findViewById(R.id.main))
        ativarBotaoVoltar(this)
        ativarSairRapido(this)

        findViewById<View>(R.id.btnAjuda112).setOnClickListener {
            ligarPara(this, "112")
        }
        findViewById<View>(R.id.btnAjudaMensagem).setOnClickListener {
            // Abre a mensagem rápida (SOS) ou avisa se ainda falta configurar
            abrirSosOuAvisar(this, pedidoPermissoes)
        }
        findViewById<View>(R.id.btnAjudaLinha).setOnClickListener {
            ligarPara(this, "800202148")
        }
        findViewById<View>(R.id.btnAjudaSms).setOnClickListener {
            // Abre a app de mensagens com o 3060 já escrito
            val sms = Intent(Intent.ACTION_SENDTO, Uri.parse("smsto:3060"))
            abrirOuAvisar(this, sms, R.string.sem_app)
        }
        findViewById<View>(R.id.btnAjudaApav).setOnClickListener {
            ligarPara(this, "116006")
        }
        findViewById<View>(R.id.btnAjuda144).setOnClickListener {
            ligarPara(this, "144")
        }
        findViewById<View>(R.id.btnPlano).setOnClickListener {
            startActivity(Intent(this, PlanoSegurancaActivity::class.java))
        }
    }
}
