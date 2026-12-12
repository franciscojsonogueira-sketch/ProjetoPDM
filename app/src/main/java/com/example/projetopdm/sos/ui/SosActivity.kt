package com.example.projetopdm.sos.ui

import android.Manifest
import android.annotation.SuppressLint
import android.os.Bundle
import android.view.MotionEvent
import android.view.View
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
import com.example.projetopdm.quiz.sairDaApp
import com.example.projetopdm.sos.domain.SosState
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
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

        // Texto do estado do envio, em frases que a vítima percebe
        tvEstado.textAlignment = View.TEXT_ALIGNMENT_CENTER

        var hideJob: Job? = null
        var exitJob: Job? = null

        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.state.collect { state ->
                    hideJob?.cancel()
                    exitJob?.cancel()

                    when (state) {
                        SosState.Idle -> {
                            tvEstado.visibility = View.VISIBLE
                            tvEstado.text = "Desliza para a direita"
                        }
                        SosState.Sending -> {
                            // Se já estava oculto (a re-tentar silenciosamente), continua oculto para não piscar
                            if (tvEstado.visibility == View.VISIBLE) {
                                tvEstado.text = "A enviar…"
                            }
                        }
                        SosState.Pending, SosState.PartialFailure -> {
                            tvEstado.visibility = View.VISIBLE
                            tvEstado.text = when (state) {
                                SosState.Pending -> "Sem rede. A tentar outra vez…\nNão feches a app."
                                else -> "Só alguns contactos receberam.\nA tentar outra vez…"
                            }
                            // Passados 2 segundos, oculta o texto (ecrã fica todo preto, app continua a tentar)
                            hideJob = lifecycleScope.launch {
                                delay(2000)
                                tvEstado.visibility = View.INVISIBLE
                            }
                        }
                        SosState.Sent -> {
                            tvEstado.visibility = View.VISIBLE
                            tvEstado.text = "Mensagem enviada."
                            exitJob = lifecycleScope.launch {
                                delay(2000)
                                if (viewModel.state.value == SosState.Sent) {
                                    sairDaApp(this@SosActivity)
                                }
                            }
                        }
                        SosState.Failed -> {
                            tvEstado.visibility = View.VISIBLE
                            tvEstado.text = "Não foi possível enviar.\nSe estiveres em perigo, liga 112."
                        }
                    }
                }
            }
        }
    }
}