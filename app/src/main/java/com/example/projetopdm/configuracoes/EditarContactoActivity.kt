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

class EditarContactoActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_editar_contacto)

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

            if (!telefone.matches(Regex("^[0-9]{9}$"))) {
                editTelefone.error = "Introduz um número de telefone com 9 dígitos"
                return@setOnClickListener
            }

            btnGuardar.isEnabled = false

            //---------------------------------------------------------------------------------------

            lifecycleScope.launch {
                try {
                    // Manter o ID original e atualizar os restantes campos
                    val contactoAtualizado = Contacto(
                        id = id,
                        nome = nome,
                        telefone = telefone
                    )

                    val db = AppDatabase.getDatabase(this@EditarContactoActivity)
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
