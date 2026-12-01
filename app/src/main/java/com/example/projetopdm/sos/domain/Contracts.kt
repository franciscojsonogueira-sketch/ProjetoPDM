package com.example.projetopdm.sos.domain

interface ContactsRepository {
    suspend fun getContacts(): List<TrustedContact>
}

interface HelpMessageRepository {
    suspend fun getMessage(): String
}

interface ReferenceLocationRepository {
    suspend fun getReferenceLocation(): ReferenceLocation
}

interface LocationProvider {
    suspend fun getCoordinates(): Coordinates?
}

interface AlertSender {
    suspend fun send(contact: TrustedContact, message: String): Result<Unit>
}