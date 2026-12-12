package com.example.projetopdm.configuracoes

import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.projetopdm.R
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.lifecycle.lifecycleScope
import com.example.projetopdm.database.AppDatabase
import com.example.projetopdm.database.Contacto
import kotlinx.coroutines.launch
import com.example.projetopdm.quiz.ativarBotaoVoltar
import com.example.projetopdm.quiz.ativarSairRapido

class AdicionarContactoActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_adicionar_contacto)

        // Seta "Voltar" e botão "Sair rápido" (funções do módulo quiz)
        ativarBotaoVoltar(this)
        ativarSairRapido(this)

//--------------------------------------------------------------------------------------

        val editNome = findViewById<EditText>(R.id.editNome)
        val editTelefone = findViewById<EditText>(R.id.editTelefone)
        val btnGuardar = findViewById<Button>(R.id.btnGuardarContacto)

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

            btnGuardar.isEnabled = false  // Impedir vários cliques enquanto o contacto é guardado
//------------------------------------------------------------------------------------------------

            lifecycleScope.launch {
                try {
                    val db = AppDatabase.getDatabase(this@AdicionarContactoActivity)

                    // Não deixar guardar o mesmo número duas vezes (o SOS enviaria 2 SMS à mesma pessoa)
                    var repetido = false
                    for (c in db.contactoDao().obterTodos()) {
                        if (c.telefone == telefone) {
                            repetido = true
                        }
                    }
                    if (repetido) {
                        editTelefone.error = "Este número já está nos teus contactos"
                        btnGuardar.isEnabled = true
                        return@launch
                    }

                    //cria o objeto contacto coms os dados introduzidos
                    val contacto = Contacto(
                        nome = nome,
                        telefone = telefone
                    )

                    db.contactoDao().inserir(contacto)

                    Toast.makeText(
                        this@AdicionarContactoActivity,
                        "Contacto guardado com sucesso",
                        Toast.LENGTH_SHORT
                    ).show()

                    finish() //fecha formulario e volta a ContactosActivity

                } catch (e: Exception) {

                    // Reativar o botão caso ocorra um erro
                    btnGuardar.isEnabled = true

                    Toast.makeText(
                        this@AdicionarContactoActivity,
                        "Erro ao guardar contacto",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
        }
    }
}
