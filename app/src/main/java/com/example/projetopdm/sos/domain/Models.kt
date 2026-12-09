package com.example.projetopdm.sos.domain

data class TrustedContact(
    val id: Long,
    val name: String,
    val phone: String
)

data class ReferenceLocation(
    val useCurrentLocation: Boolean,
    val address: String
)

data class Coordinates(
    val latitude: Double,
    val longitude: Double
)

sealed interface SosState {
    data object Idle : SosState
    data object Sending : SosState
    data object Pending : SosState
    data object Sent : SosState
    data object PartialFailure : SosState
    data object Failed : SosState
}

data class SosOutcome(
    val state: SosState,
    val remaining: List<TrustedContact>
)