package com.example.projetopdm.configuracoes

import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.projetopdm.R
import android.content.Intent
import android.widget.LinearLayout

class SettingsActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_settings)

        //---------------------------------------------------------------------------


        //Ligar Botoes

        val btnContactos = findViewById<LinearLayout>(R.id.btnContactos)
        val btnMensagem = findViewById<LinearLayout>(R.id.btnMensagem)
        val btnLocal = findViewById<LinearLayout>(R.id.btnLocal)
        val btnAjuda = findViewById<LinearLayout>(R.id.btnAjuda)

        btnContactos.setOnClickListener {
            val intent = Intent(this, ContactosActivity::class.java)
            startActivity(intent)
        }

        btnMensagem.setOnClickListener {
            val intent = Intent(this, MensagemActivity::class.java)
            startActivity(intent)
        }

        btnLocal.setOnClickListener {
            val intent = Intent(this, LocalReferenciaActivity::class.java)
            startActivity(intent)
        }


        //-----------------------------------------------------------------------------------------


    }
}