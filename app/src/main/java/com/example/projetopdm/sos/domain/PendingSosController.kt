package com.example.projetopdm.sos.domain

import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull

class PendingSosController(
    private val sendSosAlert: SendSosAlertUseCase,
    private val scope: CoroutineScope,
    private val clock: () -> Long = { System.currentTimeMillis() },
    private val retryIntervalMs: Long = 30_000L
) {
    private val _state = MutableStateFlow<SosState>(SosState.Idle)
    val state: StateFlow<SosState> = _state.asStateFlow()

    private val wakeUp = Channel<Unit>(Channel.CONFLATED)
    private var job: Job? = null

    /** Inicia um pedido. Se já houver um em curso, não cria outro, tenta outra vez. */
    fun trigger() {
        if (job?.isActive == true) {
            retryNow()
            return
        }
        job = scope.launch { run() }
    }

    /** Para ser chamado quando houver rede . */
    fun retryNow() {
        wakeUp.trySend(Unit)
    }

    fun cancel() {
        job?.cancel()
        job = null
        wakeUp.tryReceive()
        _state.value = SosState.Idle
    }

    private suspend fun run() {
        val requestedAt = clock()
        var remaining: List<TrustedContact>? = null
        var firstAttempt = true

        while (true) {
            wakeUp.tryReceive()
            _state.value = SosState.Sending

            val outcome = try {
                sendSosAlert(
                    only = remaining,
                    requestedAtMillis = if (firstAttempt) null else requestedAt
                )
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                null
            }
            firstAttempt = false

            if (outcome != null) {
                if (outcome.state == SosState.Sent) {
                    _state.value = SosState.Sent
                    return
                }
                if (outcome.remaining.isEmpty()) {
                    // sem contactos: repetir não resolve
                    _state.value = SosState.Failed
                    return
                }
                remaining = outcome.remaining
            }

            _state.value = SosState.Pending
            withTimeoutOrNull(retryIntervalMs) { wakeUp.receive() }
        }
    }
}