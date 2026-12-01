package com.example.projetopdm.sos.data

import android.content.Context
import com.example.projetopdm.R
import com.example.projetopdm.database.AppDatabase
import com.example.projetopdm.sos.domain.ContactsRepository
import com.example.projetopdm.sos.domain.HelpMessageRepository
import com.example.projetopdm.sos.domain.ReferenceLocation
import com.example.projetopdm.sos.domain.ReferenceLocationRepository
import com.example.projetopdm.sos.domain.TrustedContact
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

// Nomes usados em MensagemActivity e LocalReferenciaActivity
private const val PREFS_NAME = "configuracoes_sos"
private const val KEY_HELP_MESSAGE = "mensagem_ajuda"
private const val KEY_REFERENCE_ADDRESS = "local_referencia"

/** Lê os contactos de confiança guardados na base de dados. */
class SettingsContactsRepository(context: Context) : ContactsRepository {

    private val dao = AppDatabase.getDatabase(context).contactoDao()

    override suspend fun getContacts(): List<TrustedContact> =
        dao.obterTodos().map { TrustedContact(it.id.toLong(), it.nome, it.telefone) }
}

/** Lê a mensagem de ajuda; se não existir, usa a mensagem padrão. */
class SettingsHelpMessageRepository(context: Context) : HelpMessageRepository {

    private val appContext = context.applicationContext

    override suspend fun getMessage(): String = withContext(Dispatchers.IO) {
        val saved = appContext
            .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getString(KEY_HELP_MESSAGE, null)
        if (saved.isNullOrBlank()) appContext.getString(R.string.mensagem_padrao) else saved
    }
}

/**
 * Lê a morada de referência. Tenta-se sempre a localização atual
 * e usa a morada como alternativa, daí useCurrentLocation ser sempre true.
 */
class SettingsReferenceLocationRepository(context: Context) : ReferenceLocationRepository {

    private val appContext = context.applicationContext

    override suspend fun getReferenceLocation(): ReferenceLocation = withContext(Dispatchers.IO) {
        val address = appContext
            .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getString(KEY_REFERENCE_ADDRESS, "") ?: ""
        ReferenceLocation(useCurrentLocation = true, address = address)
    }
}