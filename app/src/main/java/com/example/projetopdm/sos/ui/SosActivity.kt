package com.example.projetopdm.sos.ui

import android.Manifest
import android.annotation.SuppressLint
import android.os.Bundle
import android.view.MotionEvent
import android.widget.FrameLayout
import android.widget.TextView
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.example.projetopdm.R
import com.example.projetopdm.sos.domain.SosState
import kotlinx.coroutines.launch

class SosActivity : AppCompatActivity() {

    private val viewModel: SosViewModel by viewModels()

    // Pedir permissões ao abrir
    private val permissionLauncher =
        registerForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { }

    private var touchStartX = 0f

    @SuppressLint("ClickableViewAccessibility")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_sos)

        val root = findViewById<FrameLayout>(R.id.sosRoot)
        val tvEstado = findViewById<TextView>(R.id.tvEstadoSos)

        // Ecrã sempre ligado
        root.keepScreenOn = true

        // Barras do sistema escondidas (reaparecem temporariamente ao deslizar da borda)
        val controller = WindowCompat.getInsetsController(window, window.decorView)
        controller.systemBarsBehavior =
            WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        controller.hide(WindowInsetsCompat.Type.systemBars())

        permissionLauncher.launch(
            arrayOf(
                Manifest.permission.SEND_SMS,
                Manifest.permission.ACCESS_FINE_LOCATION,
                Manifest.permission.ACCESS_COARSE_LOCATION
            )
        )

        // Trigger provisório (deslizar para a direita, 60% da largura)
        root.setOnTouchListener { _, event ->
            when (event.actionMasked) {
                MotionEvent.ACTION_DOWN -> touchStartX = event.x
                MotionEvent.ACTION_UP -> {
                    if (event.x - touchStartX > root.width * 0.6f) viewModel.onTrigger()
                }
            }
            true
        }

        // Só para testes
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.state.collect { state ->
                    tvEstado.text = when (state) {
                        SosState.Idle -> "Deslize para a direita"
                        SosState.Sending -> "A enviar..."
                        SosState.Pending -> "Pendente"
                        SosState.Sent -> "Pedido enviado"
                        SosState.PartialFailure -> "Parcial"
                        SosState.Failed -> "Falhou"
                    }
                }
            }
        }
    }
}