package com.example.projetopdm.configuracoes

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.projetopdm.R
import com.example.projetopdm.quiz.ativarBotaoVoltar
import com.example.projetopdm.quiz.ativarSairRapido
import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat

class LocalReferenciaActivity : AppCompatActivity() {

    // Pedido de autorização de localização: o SOS usa-a para enviar a localização atual.
    // Se não for dada, o SOS usa a morada de referência guardada neste ecrã.
    private val pedidoLocalizacao =
        registerForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { respostas ->
            if (!respostas.containsValue(true)) {
                Toast.makeText(
                    this,
                    "Sem localização: o SOS vai usar a morada de referência.",
                    Toast.LENGTH_LONG
                ).show()
            }
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_local_referencia)

        // Seta "Voltar" e botão "Sair rápido" (funções do módulo quiz)
        ativarBotaoVoltar(this)
        ativarSairRapido(this)

        //------------------------------------------------------------------------------------------

        // Pedir a autorização de localização, se ainda não foi dada
        val temLocalizacao =
            ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED ||
            ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED
        if (!temLocalizacao) {
            pedidoLocalizacao.launch(
                arrayOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION)
            )
        }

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

            // Campo vazio = apagar a morada (ex.: a pessoa mudou de casa ou não a quer guardada)
            if (morada.isEmpty()) {
                preferencias.edit()
                    .remove("local_referencia")
                    .commit()

                Toast.makeText(
                    this,
                    "Morada removida",
                    Toast.LENGTH_SHORT
                ).show()

                finish()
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
