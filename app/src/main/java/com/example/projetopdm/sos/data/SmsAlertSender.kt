package com.example.projetopdm.sos.data

import android.Manifest
import android.app.Activity
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.PackageManager
import android.os.Build
import android.telephony.SmsManager
import androidx.core.content.ContextCompat
import com.example.projetopdm.sos.domain.AlertSender
import com.example.projetopdm.sos.domain.TrustedContact
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withTimeoutOrNull
import java.util.UUID
import kotlin.coroutines.resume

class SmsAlertSender(context: Context) : AlertSender {

    private val appContext = context.applicationContext

    override suspend fun send(contact: TrustedContact, message: String): Result<Unit> {
        val granted = ContextCompat.checkSelfPermission(
            appContext, Manifest.permission.SEND_SMS
        ) == PackageManager.PERMISSION_GRANTED
        if (!granted) return Result.failure(SecurityException("Sem permissão para enviar SMS"))

        return withTimeoutOrNull(SEND_TIMEOUT_MS) { sendAndAwait(contact.phone, message) }
            ?: Result.failure(Exception("Tempo esgotado no envio"))
    }

    private suspend fun sendAndAwait(phone: String, message: String): Result<Unit> =
        suspendCancellableCoroutine { cont ->
            val smsManager = smsManager()
            val parts = smsManager.divideMessage(message)
            val action = "$SENT_ACTION_PREFIX${UUID.randomUUID()}"

            var remaining = parts.size
            var failed = false
            var registered = true

            val receiver = object : BroadcastReceiver() {
                override fun onReceive(context: Context, intent: Intent) {
                    if (resultCode != Activity.RESULT_OK) failed = true
                    remaining--
                    if (remaining == 0) {
                        unregisterOnce()
                        if (cont.isActive) {
                            cont.resume(
                                if (failed) Result.failure(Exception("Falha no envio do SMS"))
                                else Result.success(Unit)
                            )
                        }
                    }
                }

                fun unregisterOnce() {
                    if (registered) {
                        registered = false
                        runCatching { appContext.unregisterReceiver(this) }
                    }
                }
            }

            ContextCompat.registerReceiver(
                appContext,
                receiver,
                IntentFilter(action),
                ContextCompat.RECEIVER_NOT_EXPORTED
            )
            cont.invokeOnCancellation { receiver.unregisterOnce() }

            try {
                val sentIntents = ArrayList<PendingIntent>()
                repeat(parts.size) { index ->
                    sentIntents.add(
                        PendingIntent.getBroadcast(
                            appContext,
                            index,
                            Intent(action).setPackage(appContext.packageName),
                            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
                        )
                    )
                }

                if (parts.size == 1) {
                    smsManager.sendTextMessage(phone, null, message, sentIntents[0], null)
                } else {
                    smsManager.sendMultipartTextMessage(phone, null, parts, sentIntents, null)
                }
            } catch (e: Exception) {
                receiver.unregisterOnce()
                if (cont.isActive) cont.resume(Result.failure(e))
            }
        }

    @Suppress("DEPRECATION")
    private fun smsManager(): SmsManager =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            appContext.getSystemService(SmsManager::class.java)
        } else {
            SmsManager.getDefault()
        }

    private companion object {
        const val SEND_TIMEOUT_MS = 20_000L
        const val SENT_ACTION_PREFIX = "com.example.projetopdm.SMS_SENT_"
    }
}