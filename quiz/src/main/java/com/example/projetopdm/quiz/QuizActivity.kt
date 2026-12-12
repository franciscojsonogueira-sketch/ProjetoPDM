package com.example.projetopdm.quiz

import android.content.Intent
import android.content.res.ColorStateList
import android.os.Bundle
import android.view.View
import android.view.WindowManager
import android.widget.Button
import android.widget.RadioGroup
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.google.android.material.progressindicator.LinearProgressIndicator

/**
 * Ecrã das perguntas do quiz "Está tudo bem?".
 *
 * 1. Mostra as 12 perguntas principais, uma de cada vez.
 * 2. Se a pessoa respondeu "Sim" a pelo menos uma, mostra um ecrã de transição
 *    e depois as 10 perguntas de risco.
 * 3. No fim, abre o ecrã de resultado.
 *
 * Ao tocar numa resposta, passa sozinho à pergunta seguinte (depois de uma pequena pausa).
 * O resultado nunca abre sozinho: aparece o botão "Ver resultado".
 *
 * As respostas ficam só em memória: nunca são gravadas no telemóvel.
 */
class QuizActivity : AppCompatActivity() {

    companion object {
        // Nomes usados para enviar as respostas para o ecrã de resultado
        const val EXTRA_IDS = "ids"
        const val EXTRA_RESPOSTAS = "respostas"
    }

    // Todas as perguntas: primeiro as 12 principais, depois as 10 de risco
    private val perguntas = BancoPerguntas.doGrupo(Grupo.NUCLEO) + BancoPerguntas.doGrupo(Grupo.RISCO)
    private val numPrincipais = BancoPerguntas.doGrupo(Grupo.NUCLEO).size

    // A resposta a cada pergunta (no início, nenhuma está respondida)
    private val respostas = IntArray(perguntas.size) { Resposta.SEM_RESPOSTA }

    // Posição da pergunta que está no ecrã
    private var indice = 0

    // true enquanto o código marca a resposta antiga (ao voltar atrás), para não avançar sozinho
    private var aMostrarPergunta = false

    // Avançar para a pergunta seguinte (usado com uma pequena pausa depois de responder)
    private val avancar = Runnable { perguntaSeguinte() }

    private lateinit var layoutPergunta: View
    private lateinit var layoutTransicao: View
    private lateinit var tvProgresso: TextView
    private lateinit var barraProgresso: LinearProgressIndicator
    private lateinit var tvCategoria: TextView
    private lateinit var tvPergunta: TextView
    private lateinit var rgRespostas: RadioGroup
    private lateinit var btnAnterior: Button
    private lateinit var btnSeguinte: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Privacidade: este ecrã não aparece na lista de apps recentes nem em capturas de ecrã
        window.setFlags(WindowManager.LayoutParams.FLAG_SECURE, WindowManager.LayoutParams.FLAG_SECURE)
        enableEdgeToEdge()
        setContentView(R.layout.activity_quiz)
        aplicarInsets(findViewById(R.id.main))
        ativarBotaoVoltar(this)
        ativarSairRapido(this)

        layoutPergunta = findViewById(R.id.layoutPergunta)
        layoutTransicao = findViewById(R.id.layoutTransicao)
        tvProgresso = findViewById(R.id.tvProgresso)
        barraProgresso = findViewById(R.id.barraProgresso)
        tvCategoria = findViewById(R.id.tvCategoria)
        tvPergunta = findViewById(R.id.tvPergunta)
        rgRespostas = findViewById(R.id.rgRespostas)
        btnAnterior = findViewById(R.id.btnAnterior)
        btnSeguinte = findViewById(R.id.btnSeguinte)

        btnAnterior.setOnClickListener { perguntaAnterior() }
        btnSeguinte.setOnClickListener { perguntaSeguinte() }

        // Ao tocar numa resposta: guarda-a e avança sozinho
        rgRespostas.setOnCheckedChangeListener { _, idMarcado ->
            if (!aMostrarPergunta && idMarcado != -1) {
                respostaTocada()
            }
        }

        // Botões do ecrã de transição
        findViewById<Button>(R.id.btnContinuar).setOnClickListener {
            indice = numPrincipais // primeira pergunta de risco
            mostrarPergunta()
        }
        findViewById<Button>(R.id.btnVerResultadoJa).setOnClickListener {
            abrirResultado(numPrincipais)
        }

        mostrarPergunta()
    }

    /** A pessoa tocou numa resposta. */
    private fun respostaTocada() {
        guardarResposta()
        rgRespostas.removeCallbacks(avancar)

        if (levaAoResultado()) {
            // Última pergunta: não abre o resultado sozinho, mostra o botão "Ver resultado"
            btnSeguinte.setText(R.string.ver_resultado)
            btnSeguinte.visibility = View.VISIBLE
        } else {
            // Pausa curta para a pessoa ver a opção marcada antes de mudar de pergunta
            rgRespostas.postDelayed(avancar, 400)
        }
    }

    /**
     * true se, depois desta pergunta, o próximo passo é o resultado:
     * a última de todas, ou a última das 12 principais sem nenhum "Sim".
     */
    private fun levaAoResultado(): Boolean {
        if (indice == perguntas.size - 1) {
            return true
        }
        if (indice == numPrincipais - 1 && !Avaliacao.mostrarParteRisco(respostas, numPrincipais)) {
            return true
        }
        return false
    }

    private fun perguntaAnterior() {
        rgRespostas.removeCallbacks(avancar)
        guardarResposta()
        if (indice > 0) {
            indice--
            mostrarPergunta()
        }
    }

    private fun perguntaSeguinte() {
        val resposta = respostaEscolhida()
        if (resposta == Resposta.SEM_RESPOSTA) {
            Toast.makeText(this, R.string.escolhe_resposta, Toast.LENGTH_SHORT).show()
            return
        }
        respostas[indice] = resposta

        val ultimaPrincipal = numPrincipais - 1
        val ultimaDeTodas = perguntas.size - 1

        if (indice == ultimaPrincipal) {
            // Fim das 12 principais: só passa às de risco se houver pelo menos um "Sim"
            if (Avaliacao.mostrarParteRisco(respostas, numPrincipais)) {
                mostrarTransicao()
            } else {
                abrirResultado(numPrincipais)
            }
        } else if (indice == ultimaDeTodas) {
            abrirResultado(perguntas.size)
        } else {
            indice++
            mostrarPergunta()
        }
    }

    private fun mostrarTransicao() {
        layoutPergunta.visibility = View.GONE
        layoutTransicao.visibility = View.VISIBLE
    }

    private fun mostrarPergunta() {
        rgRespostas.removeCallbacks(avancar)
        layoutTransicao.visibility = View.GONE
        layoutPergunta.visibility = View.VISIBLE

        val pergunta = perguntas[indice]

        // A contagem é feita em cada parte: "3 de 12" e depois "1 de 10"
        val posicao: Int
        val total: Int
        if (indice < numPrincipais) {
            posicao = indice + 1
            total = numPrincipais
        } else {
            posicao = indice - numPrincipais + 1
            total = perguntas.size - numPrincipais
        }
        tvProgresso.text = getString(R.string.progresso, posicao, total)
        barraProgresso.max = total
        barraProgresso.progress = posicao
        tvCategoria.text = pergunta.categoria.nome
        // Etiqueta com a cor do tipo de violência
        val corFundo = ContextCompat.getColor(this, pergunta.categoria.corFundo)
        val corTexto = ContextCompat.getColor(this, pergunta.categoria.corTexto)
        tvCategoria.backgroundTintList = ColorStateList.valueOf(corFundo)
        tvCategoria.setTextColor(corTexto)
        tvPergunta.text = pergunta.texto

        // Se a pessoa voltou atrás, volta a marcar a resposta que já tinha dado
        // (aMostrarPergunta = true para isto não contar como um toque)
        aMostrarPergunta = true
        if (respostas[indice] == Resposta.SIM) {
            rgRespostas.check(R.id.rbSim)
        } else if (respostas[indice] == Resposta.NAO) {
            rgRespostas.check(R.id.rbNao)
        } else if (respostas[indice] == Resposta.NAO_SEI) {
            rgRespostas.check(R.id.rbNaoSei)
        } else {
            rgRespostas.clearCheck()
        }
        aMostrarPergunta = false

        // Na primeira pergunta não há "Anterior" (fica invisível, em vez de cinzento e desativado)
        if (indice > 0) {
            btnAnterior.visibility = View.VISIBLE
        } else {
            btnAnterior.visibility = View.INVISIBLE
        }

        // "Seguinte" só aparece numa pergunta já respondida (quando se volta atrás),
        // porque tocar na mesma resposta não avança. Nas outras, basta tocar numa resposta.
        if (respostas[indice] == Resposta.SEM_RESPOSTA) {
            btnSeguinte.visibility = View.INVISIBLE
        } else {
            btnSeguinte.visibility = View.VISIBLE
            if (levaAoResultado()) {
                btnSeguinte.setText(R.string.ver_resultado)
            } else {
                btnSeguinte.setText(R.string.seguinte)
            }
        }
    }

    /** Devolve a opção marcada (Sim, Não ou Não sei). */
    private fun respostaEscolhida(): Int {
        val idMarcado = rgRespostas.checkedRadioButtonId
        if (idMarcado == R.id.rbSim) return Resposta.SIM
        if (idMarcado == R.id.rbNao) return Resposta.NAO
        if (idMarcado == R.id.rbNaoSei) return Resposta.NAO_SEI
        return Resposta.SEM_RESPOSTA
    }

    private fun guardarResposta() {
        val resposta = respostaEscolhida()
        if (resposta != Resposta.SEM_RESPOSTA) {
            respostas[indice] = resposta
        }
    }

    /** Abre o resultado com as primeiras [quantas] perguntas (12 ou 22). */
    private fun abrirResultado(quantas: Int) {
        val ids = ArrayList<String>()
        val respostasDadas = IntArray(quantas)
        for (i in 0 until quantas) {
            ids.add(perguntas[i].id)
            respostasDadas[i] = respostas[i]
        }

        val intent = Intent(this, ResultadoActivity::class.java)
        intent.putStringArrayListExtra(EXTRA_IDS, ids)
        intent.putExtra(EXTRA_RESPOSTAS, respostasDadas)
        startActivity(intent)
        finish() // ao carregar em "voltar" no resultado, não se regressa às perguntas
    }
}
