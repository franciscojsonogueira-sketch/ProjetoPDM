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

class AdicionarContactoActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_adicionar_contacto)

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

            if (!telefone.matches(Regex("^[0-9]{9}$"))) {
                editTelefone.error = "Introduz um número de telefone com 9 dígitos"
                return@setOnClickListener
            }

            btnGuardar.isEnabled = false  // Impedir vários cliques enquanto o contacto é guardado
//------------------------------------------------------------------------------------------------

            lifecycleScope.launch {
                try {
                    //cria o objeto contacto coms os dados introduzidos
                    val contacto = Contacto(
                        nome = nome,
                        telefone = telefone
                    )

                    val db = AppDatabase.getDatabase(this@AdicionarContactoActivity)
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
