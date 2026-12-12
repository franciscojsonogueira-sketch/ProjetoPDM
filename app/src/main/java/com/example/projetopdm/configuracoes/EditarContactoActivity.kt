package com.example.projetopdm.configuracoes

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.projetopdm.R
import com.example.projetopdm.database.AppDatabase
import com.example.projetopdm.database.Contacto
import kotlinx.coroutines.launch
import com.example.projetopdm.quiz.ativarBotaoVoltar
import com.example.projetopdm.quiz.ativarSairRapido

class EditarContactoActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_editar_contacto)

        // Seta "Voltar" e botão "Sair rápido" (funções do módulo quiz)
        ativarBotaoVoltar(this)
        ativarSairRapido(this)

        //-----------------------------------------------------------------------------------

        val editNome = findViewById<EditText>(R.id.editNome)
        val editTelefone = findViewById<EditText>(R.id.editTelefone)
        val btnGuardar = findViewById<Button>(R.id.btnGuardarContacto)

        // Receber os dados enviados pelo Adapter
        val id = intent.getIntExtra("contacto_id", -1)
        val nomeOriginal = intent.getStringExtra("contacto_nome") ?: ""
        val telefoneOriginal = intent.getStringExtra("contacto_telefone") ?: ""

        if (id == -1) {
            finish()
            return
        }

        // Apresentar os dados atuais no formulário
        editNome.setText(nomeOriginal)
        editTelefone.setText(telefoneOriginal)

        btnGuardar.setOnClickListener {
            val nome = editNome.text.toString().trim()
            val telefone = editTelefone.text.toString().trim()

            if (nome.isEmpty()) {
                editNome.error = "Introduz um nome"
                return@setOnClickListener
            }

            // Só números de telemóvel portugueses (91, 92, 93 ou 96): um número fixo não recebe SMS
            if (!telefone.matches(Regex("^9[1236][0-9]{7}$"))) {
                editTelefone.error = "Introduz um número de telemóvel (9 dígitos, começado por 9)"
                return@setOnClickListener
            }

            btnGuardar.isEnabled = false

            //---------------------------------------------------------------------------------------

            lifecycleScope.launch {
                try {
                    val db = AppDatabase.getDatabase(this@EditarContactoActivity)

                    // Não deixar guardar o mesmo número duas vezes (o SOS enviaria 2 SMS à mesma pessoa)
                    var repetido = false
                    for (c in db.contactoDao().obterTodos()) {
                        if (c.telefone == telefone && c.id != id) {
                            repetido = true
                        }
                    }
                    if (repetido) {
                        editTelefone.error = "Este número já está nos teus contactos"
                        btnGuardar.isEnabled = true
                        return@launch
                    }

                    // Manter o ID original e atualizar os restantes campos
                    val contactoAtualizado = Contacto(
                        id = id,
                        nome = nome,
                        telefone = telefone
                    )

                    db.contactoDao().atualizar(contactoAtualizado)

                    Toast.makeText(
                        this@EditarContactoActivity,
                        "Contacto atualizado com sucesso",
                        Toast.LENGTH_SHORT
                    ).show()

                    finish()

                } catch (e: Exception) {
                    btnGuardar.isEnabled = true

                    Toast.makeText(
                        this@EditarContactoActivity,
                        "Erro ao atualizar contacto",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
        }
    }
}
