package com.example.projetopdm.quiz

import android.content.Intent
import android.content.res.ColorStateList
import android.os.Bundle
import android.text.Html
import android.text.TextUtils
import android.view.View
import android.view.WindowManager
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import com.example.projetopdm.quiz.jogos.TiposViolenciaActivity
import com.google.android.material.chip.Chip
import com.google.android.material.chip.ChipGroup

/**
 * Resultado do quiz, de cima para baixo:
 * 1. Perigo elevado (só se houver): ligar 112 ou mensagem rápida.
 * 2. Resumo: quantos sinais e de que tipos.
 * 3. Próximo passo: linha de apoio e plano de segurança.
 * 4. O que a pessoa assinalou: um cartão fechado por tipo, que abre com a explicação.
 * 5. Mais ajuda.
 */
class ResultadoActivity : AppCompatActivity() {

    // Pedido de autorizações (SMS e localização) para a mensagem rápida; depois de autorizar, abre-a
    private val pedidoPermissoes =
        registerForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) {
            depoisDoPedidoDePermissoes(this, true)
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Privacidade: este ecrã não aparece na lista de apps recentes nem em capturas de ecrã
        window.setFlags(WindowManager.LayoutParams.FLAG_SECURE, WindowManager.LayoutParams.FLAG_SECURE)
        enableEdgeToEdge()
        setContentView(R.layout.activity_resultado)
        aplicarInsets(findViewById(R.id.main))
        ativarBotaoVoltar(this)
        ativarSairRapido(this)

        // Receber as perguntas e as respostas enviadas pelo QuizActivity
        val ids = intent.getStringArrayListExtra(QuizActivity.EXTRA_IDS) ?: ArrayList()
        val respostas = intent.getIntArrayExtra(QuizActivity.EXTRA_RESPOSTAS) ?: IntArray(0)

        val perguntas = ArrayList<Pergunta>()
        for (id in ids) {
            perguntas.add(BancoPerguntas.porId(id))
        }
        val resultado = Avaliacao.calcular(perguntas, respostas)

        // 1. Perigo elevado
        val layoutPerigo = findViewById<View>(R.id.layoutPerigo)
        if (resultado.perigoCritico) {
            layoutPerigo.visibility = View.VISIBLE
        } else {
            layoutPerigo.visibility = View.GONE
        }

        // 2. Resumo
        mostrarResumo(resultado)

        // 3. Próximo passo (o plano só aparece se houver pelo menos um sinal)
        val btnPlano = findViewById<Button>(R.id.btnPlanoSeguranca)
        if (resultado.sinais.isNotEmpty()) {
            btnPlano.visibility = View.VISIBLE
        } else {
            btnPlano.visibility = View.GONE
        }

        // 4. Cartões com o que a pessoa assinalou
        mostrarSinais(resultado)

        // Botões
        findViewById<Button>(R.id.btnPerigo112).setOnClickListener {
            ligarPara(this, "112")
        }
        findViewById<Button>(R.id.btnPerigoMensagem).setOnClickListener {
            abrirSosOuAvisar(this, pedidoPermissoes)
        }
        findViewById<Button>(R.id.btnLigarLinha).setOnClickListener {
            ligarPara(this, "800202148")
        }
        btnPlano.setOnClickListener {
            startActivity(Intent(this, PlanoSegurancaActivity::class.java))
        }
        findViewById<View>(R.id.btnOndeAjuda).setOnClickListener {
            startActivity(Intent(this, AjudaActivity::class.java))
        }
        findViewById<View>(R.id.btnMensagemRapida).setOnClickListener {
            // Abre a mensagem rápida (SOS) ou avisa se ainda falta configurar
            abrirSosOuAvisar(this, pedidoPermissoes)
        }
        findViewById<View>(R.id.btnTiposViolencia).setOnClickListener {
            startActivity(Intent(this, TiposViolenciaActivity::class.java))
        }
        findViewById<Button>(R.id.btnInicio).setOnClickListener {
            finish()
        }
    }

    /** Título com o número de sinais, etiquetas por tipo e uma mensagem de apoio. */
    private fun mostrarResumo(resultado: Resultado) {
        val tvResumo = findViewById<TextView>(R.id.tvResumo)
        val tvMensagem = findViewById<TextView>(R.id.tvMensagem)
        val grupoTipos = findViewById<ChipGroup>(R.id.grupoTipos)

        if (resultado.totalSinais == 0) {
            tvResumo.setText(R.string.resumo_sem_sinais)
            grupoTipos.visibility = View.GONE
            tvMensagem.setText(R.string.resumo_sem_sinais_texto)
        } else {
            if (resultado.totalSinais == 1) {
                tvResumo.setText(R.string.resumo_um_sinal)
            } else {
                tvResumo.text = getString(R.string.resumo_varios_sinais, resultado.totalSinais)
            }

            // Uma etiqueta por tipo de violência, com quantos sinais tem (ex.: "Psicológica · 2")
            for (categoria in Categoria.entries) {
                if (categoria == Categoria.RISCO) {
                    continue // os fatores de risco não são um tipo de violência
                }
                val quantos = contarSinais(resultado, categoria)
                if (quantos > 0) {
                    val etiqueta = Chip(this)
                    etiqueta.text = nomeCurto(categoria) + " · " + quantos
                    etiqueta.isClickable = false
                    etiqueta.chipBackgroundColor = ColorStateList.valueOf(getColor(categoria.corFundo))
                    etiqueta.setTextColor(getColor(categoria.corTexto))
                    etiqueta.chipStrokeWidth = 0f
                    grupoTipos.addView(etiqueta)
                }
            }

            tvMensagem.text = getText(R.string.resumo_culpa)
        }

        // Quem disse que não tem pessoas de confiança recebe também esta frase
        if (resultado.semApoio) {
            tvMensagem.text = TextUtils.concat(tvMensagem.text, "\n\n", getText(R.string.resumo_sem_apoio))
        }
    }

    /** Um cartão por tipo, fechado; ao tocar, mostra cada frase assinalada e a sua explicação. */
    private fun mostrarSinais(resultado: Resultado) {
        if (resultado.sinais.isEmpty()) {
            findViewById<View>(R.id.layoutSinais).visibility = View.GONE
            return
        }

        val lista = findViewById<LinearLayout>(R.id.listaSinais)
        for (categoria in Categoria.entries) {
            val quantos = contarSinais(resultado, categoria)
            if (quantos == 0) {
                continue
            }

            val item = layoutInflater.inflate(R.layout.item_sinais, lista, false)
            item.findViewById<View>(R.id.vPonto).backgroundTintList =
                ColorStateList.valueOf(getColor(categoria.corTexto))
            item.findViewById<TextView>(R.id.tvSinaisTitulo).text = categoria.nome
            item.findViewById<TextView>(R.id.tvSinaisNumero).text = quantos.toString()

            // Texto do cartão: a frase a negrito e a explicação por baixo, em cinzento
            var texto = ""
            for (pergunta in resultado.sinais) {
                if (pergunta.categoria == categoria) {
                    if (texto.isNotEmpty()) {
                        texto += "<br><br>"
                    }
                    texto += "<b>" + TextUtils.htmlEncode(pergunta.texto) + "</b><br>"
                    texto += "<font color='#626D73'>" + TextUtils.htmlEncode(pergunta.explicacao) + "</font>"
                }
            }
            val tvTexto = item.findViewById<TextView>(R.id.tvSinaisTexto)
            tvTexto.text = Html.fromHtml(texto, Html.FROM_HTML_MODE_COMPACT)

            // Tocar no cabeçalho abre ou fecha o cartão
            ativarAbrirFechar(this, item.findViewById(R.id.cabecalhoSinais), tvTexto, item.findViewById(R.id.ivSinaisSeta))

            lista.addView(item)
        }
    }

    /** Quantas frases deste tipo a pessoa assinalou. */
    private fun contarSinais(resultado: Resultado, categoria: Categoria): Int {
        var quantos = 0
        for (pergunta in resultado.sinais) {
            if (pergunta.categoria == categoria) {
                quantos++
            }
        }
        return quantos
    }

    /** "Violência psicológica" fica "Psicológica", para caber nas etiquetas. */
    private fun nomeCurto(categoria: Categoria): String {
        val semPrefixo = categoria.nome.removePrefix("Violência ")
        return semPrefixo.replaceFirstChar { it.uppercase() }
    }
}
