package com.example.projetopdm.sos.domain

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class SendSosAlertUseCase(
    private val contacts: ContactsRepository,
    private val messages: HelpMessageRepository,
    private val referenceLocations: ReferenceLocationRepository,
    private val locationProvider: LocationProvider,
    private val sender: AlertSender
) {
    /**
     * @param only contactos que ainda faltam notificar (null = todos).
     * @param requestedAtMillis hora do pedido original, alerta atrasado.
     */
    suspend operator fun invoke(
        only: List<TrustedContact>? = null,
        requestedAtMillis: Long? = null
    ): SosOutcome {
        val targets = only ?: contacts.getContacts()
        if (targets.isEmpty()) return SosOutcome(SosState.Failed, emptyList())

        val helpMessage = messages.getMessage()
        val reference = referenceLocations.getReferenceLocation()

        val coordinates = if (reference.useCurrentLocation) {
            locationProvider.getCoordinates()
        } else {
            null
        }

        val requestedAt = requestedAtMillis?.let {
            SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date(it))
        }

        val finalMessage = AlertMessageComposer.compose(
            helpMessage = helpMessage,
            coordinates = coordinates,
            referenceAddress = reference.address,
            requestedAt = requestedAt
        )

        val failed = targets.filter { contact ->
            runCatching { sender.send(contact, finalMessage).getOrThrow() }.isFailure
        }

        val state = when {
            failed.isEmpty() -> SosState.Sent
            failed.size < targets.size -> SosState.PartialFailure
            else -> SosState.Failed
        }
        return SosOutcome(state, failed)
    }
}