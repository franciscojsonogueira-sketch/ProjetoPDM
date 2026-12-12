package com.example.projetopdm.configuracoes

import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.projetopdm.R
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.launch
import com.example.projetopdm.database.AppDatabase
import android.content.Intent
import android.widget.Button
import androidx.appcompat.app.AlertDialog
import android.widget.Toast
import com.example.projetopdm.database.Contacto
import com.example.projetopdm.quiz.ativarBotaoVoltar
import com.example.projetopdm.quiz.ativarSairRapido
import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat

class ContactosActivity : AppCompatActivity() {

    // Pedido de autorização para enviar SMS: o SOS precisa dela para avisar os contactos.
    // É pedida aqui (e não só no SOS) para ficar tratada antes de uma emergência.
    private var jaPediuSms = false
    private val pedidoSms = registerForActivityResult(ActivityResultContracts.RequestPermission()) { autorizado ->
        if (!autorizado) {
            Toast.makeText(this, "Sem esta autorização, o SOS não consegue enviar SMS.", Toast.LENGTH_LONG).show()
        }
    }


    private val adapter = ContactoAdapter(
        contactos = emptyList(),

        // Comportamento do botão Editar
        onEditar = { contacto ->
            val intent = Intent(this, EditarContactoActivity::class.java)

            intent.putExtra("contacto_id", contacto.id)
            intent.putExtra("contacto_nome", contacto.nome)
            intent.putExtra("contacto_telefone", contacto.telefone)

            startActivity(intent)
        },

        // Comportamento do botão Eliminar
        onEliminar = { contacto ->
            confirmarEliminacao(contacto)
        }
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_contactos)

        // Seta "Voltar" e botão "Sair rápido" (funções do módulo quiz)
        ativarBotaoVoltar(this)
        ativarSairRapido(this)

        //---------------------------------------------------------------------------------

        // Buscar o recyclerView que definimos no activity_contactos
        val recyclerContactos = findViewById<RecyclerView>(R.id.recyclerContactos)

        //organizacao vertical por defeito
        recyclerContactos.layoutManager = LinearLayoutManager(this)

        recyclerContactos.adapter = adapter // associar adapter à recyclerView


        //-----------------------------------------------------------------------------------
        //ligar botao de adicionar

        val btnAdicionar = findViewById<Button>(R.id.btnAdicionarContacto)

        btnAdicionar.setOnClickListener {
            val intent = Intent(this, AdicionarContactoActivity::class.java)
            startActivity(intent)
        }

    }

    //---------------------------------------------------------------------------------------------------------------
    //consulta os contactos guardados e atualiza a lista
    private fun carregarContactos() {
        lifecycleScope.launch {
            val db = AppDatabase.getDatabase(this@ContactosActivity)

            val contactos = db.contactoDao().obterTodos()

            adapter.atualizarContactos(contactos)

            // Já há contactos: pedir a autorização de SMS, se ainda não foi dada
            if (contactos.isNotEmpty()) {
                pedirSmsSeFaltar()
            }
        }
    }


    /** Pede a autorização de SMS (só uma vez cada vez que este ecrã é aberto). */
    private fun pedirSmsSeFaltar() {
        val autorizado = ContextCompat.checkSelfPermission(this, Manifest.permission.SEND_SMS) ==
            PackageManager.PERMISSION_GRANTED
        if (!autorizado && !jaPediuSms) {
            jaPediuSms = true
            pedidoSms.launch(Manifest.permission.SEND_SMS)
        }
    }

    private fun confirmarEliminacao(contacto: Contacto) {

        AlertDialog.Builder(this)
            .setTitle("Eliminar contacto")
            .setMessage("Tens a certeza de que queres eliminar ${contacto.nome}?")
            .setNegativeButton("Cancelar", null)
            .setPositiveButton("Eliminar") { _, _ ->

                lifecycleScope.launch {
                    try {
                        // Eliminar o contacto através do DAO
                        val db = AppDatabase.getDatabase(this@ContactosActivity)
                        db.contactoDao().eliminar(contacto)

                        // Atualizar a lista apresentada
                        carregarContactos()

                        Toast.makeText(
                            this@ContactosActivity,
                            "Contacto eliminado",
                            Toast.LENGTH_SHORT
                        ).show()

                    } catch (e: Exception) {
                        Toast.makeText(
                            this@ContactosActivity,
                            "Erro ao eliminar contacto",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                }
            }
            .show()
    }



    override fun onResume() {
        super.onResume()
        //recarrega a lista apos adicionar,editar ou eliminar contactos
        carregarContactos()
    }
}
