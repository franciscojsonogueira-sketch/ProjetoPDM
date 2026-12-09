package com.example.projetopdm.sos.domain

import java.util.Locale

object AlertMessageComposer {

    fun compose(
        helpMessage: String,
        coordinates: Coordinates?,
        referenceAddress: String?,
        requestedAt: String? = null
    ): String {
        val lines = mutableListOf(helpMessage.trim())

        when {
            coordinates != null -> {
                val link = String.format(
                    Locale.US,
                    "https://www.google.com/maps?q=%.6f,%.6f",
                    coordinates.latitude,
                    coordinates.longitude
                )
                lines.add("Localização: $link")
            }
            !referenceAddress.isNullOrBlank() ->
                lines.add("Local de referência: ${referenceAddress.trim()}")
        }

        if (requestedAt != null) {
            lines.add("Pedido feito às $requestedAt")
        }

        return lines.joinToString("\n")
    }
}