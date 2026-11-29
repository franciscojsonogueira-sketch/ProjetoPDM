package com.example.projetopdm.configuracoes

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.projetopdm.R

class LocalReferenciaActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_local_referencia)

        //------------------------------------------------------------------------------------------

        // Obter os elementos definidos no XML
        val editLocal = findViewById<EditText>(R.id.editLocalReferencia)
        val btnGuardar = findViewById<Button>(R.id.btnGuardarLocal)

        // Aceder às configurações guardadas localmente
        val preferencias = getSharedPreferences(
            "configuracoes_sos",
            MODE_PRIVATE
        )

        // Recuperar a morada anteriormente guardada
        val localAtual = preferencias.getString("local_referencia", "")

        // Preencher o campo com a morada existente
        editLocal.setText(localAtual)

        //------------------------------------------------------------------------------------------

        btnGuardar.setOnClickListener {
            val morada = editLocal.text.toString().trim()

            // Verificar se foi introduzida uma morada
            if (morada.isEmpty()) {
                editLocal.error = "Introduz uma morada de referência"
                return@setOnClickListener
            }

            // Guardar a morada nas preferências da aplicação
            val guardado = preferencias.edit()
                .putString("local_referencia", morada)
                .commit()

            if (guardado) {
                Toast.makeText(
                    this,
                    "Morada guardada com sucesso",
                    Toast.LENGTH_SHORT
                ).show()

                // Regressar às configurações
                finish()
            } else {
                Toast.makeText(
                    this,
                    "Erro ao guardar a morada",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
    }
}
