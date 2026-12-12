package com.example.projetopdm.quiz.jogos

import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.ImageView
import android.widget.RadioButton
import android.widget.RadioGroup
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.progressindicator.LinearProgressIndicator
import com.example.projetopdm.quiz.R
import com.example.projetopdm.quiz.aplicarInsets
import com.example.projetopdm.quiz.ativarBotaoVoltar
import com.example.projetopdm.quiz.ativarSairRapido

/**
 * Ecrã comum aos dois jogos: "Mito ou Facto?" e "Como ajudarias?".
 *
 * 1. Mostra uma pergunta e as opções.
 * 2. Ao carregar em "Responder", mostra se acertou, a explicação e uma ilustração.
 * 3. No fim, mostra a pontuação.
 */
class JogoActivity : AppCompatActivity() {

    companion object {
        // Nome usado para dizer a este ecrã qual dos dois jogos abrir
        const val EXTRA_TIPO = "tipo"
    }

    private lateinit var tipo: TipoJogo
    private lateinit var perguntas: List<PerguntaJogo>

    private var indice = 0           // pergunta que está no ecrã
    private var pontos = 0           // respostas certas
    private var respondido = false   // true depois de carregar em "Responder"

    private lateinit var layoutJogo: View
    private lateinit var layoutFim: View
    private lateinit var tvProgresso: TextView
    private lateinit var barraProgresso: LinearProgressIndicator
    private lateinit var tvEnunciado: TextView
    private lateinit var ivIlustracao: ImageView
    private lateinit var rgOpcoes: RadioGroup
    private lateinit var rbOpcao1: RadioButton
    private lateinit var rbOpcao2: RadioButton
    private lateinit var rbOpcao3: RadioButton
    private lateinit var tvFeedback: TextView
    private lateinit var btnResponder: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_jogo)
        aplicarInsets(findViewById(R.id.main))
        ativarBotaoVoltar(this)
        ativarSairRapido(this)

        // Qual dos jogos foi escolhido (se não vier nenhum, abre o "Mito ou Facto?")
        val nomeTipo = intent.getStringExtra(EXTRA_TIPO) ?: TipoJogo.MITOS.name
        tipo = TipoJogo.valueOf(nomeTipo)

        layoutJogo = findViewById(R.id.layoutJogo)
        layoutFim = findViewById(R.id.layoutFim)
        tvProgresso = findViewById(R.id.tvProgresso)
        barraProgresso = findViewById(R.id.barraProgresso)
        tvEnunciado = findViewById(R.id.tvEnunciado)
        ivIlustracao = findViewById(R.id.ivIlustracao)
        rgOpcoes = findViewById(R.id.rgOpcoes)
        rbOpcao1 = findViewById(R.id.rbOpcao1)
        rbOpcao2 = findViewById(R.id.rbOpcao2)
        rbOpcao3 = findViewById(R.id.rbOpcao3)
        tvFeedback = findViewById(R.id.tvFeedback)
        btnResponder = findViewById(R.id.btnResponder)

        findViewById<TextView>(R.id.tvTitulo).text = tipo.titulo

        // O mesmo botão serve para "Responder" e, depois, para "Seguinte"
        btnResponder.setOnClickListener {
            if (respondido) {
                proximaPergunta()
            } else {
                responder()
            }
        }
        findViewById<Button>(R.id.btnJogarOutraVez).setOnClickListener {
            novaPartida()
        }
        findViewById<Button>(R.id.btnVoltarInicio).setOnClickListener {
            finish()
        }

        novaPartida()
    }

    private fun novaPartida() {
        perguntas = BancoJogos.novaPartida(tipo)
        indice = 0
        pontos = 0
        mostrarPergunta()
    }

    private fun mostrarPergunta() {
        respondido = false
        layoutFim.visibility = View.GONE
        layoutJogo.visibility = View.VISIBLE

        val pergunta = perguntas[indice]
        tvProgresso.text = getString(R.string.progresso, indice + 1, perguntas.size)
        barraProgresso.max = perguntas.size
        barraProgresso.progress = indice + 1
        tvEnunciado.text = pergunta.enunciado

        // O "Mito ou Facto?" tem 2 opções e o "Como ajudarias?" tem 3
        rbOpcao1.text = pergunta.opcoes[0].texto
        rbOpcao2.text = pergunta.opcoes[1].texto
        if (pergunta.opcoes.size == 3) {
            rbOpcao3.text = pergunta.opcoes[2].texto
            rbOpcao3.visibility = View.VISIBLE
        } else {
            rbOpcao3.visibility = View.GONE
        }

        rgOpcoes.clearCheck()
        rbOpcao1.isEnabled = true
        rbOpcao2.isEnabled = true
        rbOpcao3.isEnabled = true
        tvFeedback.visibility = View.GONE

        // Antes de responder: a Sofia a pensar (para a imagem não dar a resposta)
        ivIlustracao.setImageResource(R.drawable.ilustr_mito_pensar)
        ivIlustracao.contentDescription = getString(R.string.desc_pensar)

        btnResponder.setText(R.string.responder)
    }

    /** Devolve a posição da opção marcada (0, 1 ou 2), ou -1 se nenhuma estiver marcada. */
    private fun opcaoEscolhida(): Int {
        val idMarcado = rgOpcoes.checkedRadioButtonId
        if (idMarcado == R.id.rbOpcao1) return 0
        if (idMarcado == R.id.rbOpcao2) return 1
        if (idMarcado == R.id.rbOpcao3) return 2
        return -1
    }

    private fun responder() {
        val escolha = opcaoEscolhida()
        if (escolha == -1) {
            Toast.makeText(this, R.string.escolhe_resposta, Toast.LENGTH_SHORT).show()
            return
        }
        respondido = true

        val pergunta = perguntas[indice]
        val opcao = pergunta.opcoes[escolha]
        if (opcao.correta) {
            pontos++
        }

        // 1. Texto: se acertou, a explicação e a fonte
        var texto = ""
        if (opcao.correta) {
            texto += "Certo! "
        } else {
            texto += "Não exatamente. "
        }
        texto += opcao.feedback

        // No "Como ajudarias?", se errou, mostra também qual era a melhor opção
        if (!opcao.correta && tipo == TipoJogo.AJUDAR) {
            for (outra in pergunta.opcoes) {
                if (outra.correta) {
                    texto += "\n\nMelhor opção: " + outra.texto + "\n" + outra.feedback
                }
            }
        }
        if (pergunta.fonte != "") {
            texto += "\n\nFonte: " + pergunta.fonte
        }
        tvFeedback.text = texto
        tvFeedback.visibility = View.VISIBLE
        // Caixa verde se acertou, cinzenta-clara se não
        if (opcao.correta) {
            tvFeedback.setBackgroundResource(R.drawable.bg_ok)
        } else {
            tvFeedback.setBackgroundResource(R.drawable.bg_aviso)
        }

        // 2. Ilustração: a cena com a boa atitude, ou a Sofia contente/surpreendida
        if (pergunta.imagem != null) {
            ivIlustracao.setImageResource(pergunta.imagem)
            ivIlustracao.contentDescription = pergunta.descricaoImagem
        } else if (opcao.correta) {
            ivIlustracao.setImageResource(R.drawable.ilustr_mito_certo)
            ivIlustracao.contentDescription = getString(R.string.desc_certo)
        } else {
            ivIlustracao.setImageResource(R.drawable.ilustr_mito_errado)
            ivIlustracao.contentDescription = getString(R.string.desc_errado)
        }

        // 3. Já não se pode mudar a resposta
        rbOpcao1.isEnabled = false
        rbOpcao2.isEnabled = false
        rbOpcao3.isEnabled = false

        if (indice == perguntas.size - 1) {
            btnResponder.setText(R.string.ver_pontuacao)
        } else {
            btnResponder.setText(R.string.seguinte)
        }
    }

    private fun proximaPergunta() {
        indice++
        if (indice < perguntas.size) {
            mostrarPergunta()
        } else {
            mostrarFim()
        }
    }

    private fun mostrarFim() {
        layoutJogo.visibility = View.GONE
        layoutFim.visibility = View.VISIBLE
        findViewById<TextView>(R.id.tvPontuacao).text =
            getString(R.string.pontuacao, pontos, perguntas.size)
    }
}
