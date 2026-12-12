package com.example.projetopdm.configuracoes

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.projetopdm.R
import com.example.projetopdm.quiz.ativarBotaoVoltar
import com.example.projetopdm.quiz.ativarSairRapido

class MensagemActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_mensagem)

        // Seta "Voltar" e botão "Sair rápido" (funções do módulo quiz)
        ativarBotaoVoltar(this)
        ativarSairRapido(this)

        //---------------------------------------------------------------------------------

        val editMensagem = findViewById<EditText>(R.id.editMensagem)
        val btnGuardar = findViewById<Button>(R.id.btnGuardarMensagem)

        // Obter o armazenamento local das configurações
        val preferencias = getSharedPreferences("configuracoes_sos", MODE_PRIVATE)

        // Recuperar a mensagem guardada ou utilizar a mensagem padrão
        val mensagemAtual = preferencias.getString(
            "mensagem_ajuda",
            getString(R.string.mensagem_padrao)
        )

        //para ai abrir o campo estar preenchido com a ultima msg guaradada
        editMensagem.setText(mensagemAtual)

        //---------------------------------------------------------------------------------------

        btnGuardar.setOnClickListener {
            val mensagem = editMensagem.text.toString().trim()

            // Validar a mensagem antes de guardar
            if (mensagem.isEmpty()) {
                editMensagem.error = getString(R.string.mensagem_vazia)
                return@setOnClickListener
            }

            // Guardar a mensagem localmente
            val guardado = preferencias.edit()
                .putString("mensagem_ajuda", mensagem)
                .commit()

            if (guardado) {
                Toast.makeText(
                    this,
                    R.string.mensagem_guardada,
                    Toast.LENGTH_SHORT
                ).show()

                finish()
            } else {
                Toast.makeText(
                    this,
                    "Não foi possível guardar a mensagem",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
    }
}
