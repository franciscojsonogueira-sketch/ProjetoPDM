package com.example.projetopdm.sos.ui

import android.app.Application
import android.net.ConnectivityManager
import android.net.Network
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.projetopdm.sos.data.FusedLocationProvider
import com.example.projetopdm.sos.data.SettingsContactsRepository
import com.example.projetopdm.sos.data.SettingsHelpMessageRepository
import com.example.projetopdm.sos.data.SettingsReferenceLocationRepository
import com.example.projetopdm.sos.data.SmsAlertSender
import com.example.projetopdm.sos.domain.PendingSosController
import com.example.projetopdm.sos.domain.SendSosAlertUseCase

class SosViewModel(app: Application) : AndroidViewModel(app) {

    private val controller = PendingSosController(
        sendSosAlert = SendSosAlertUseCase(
            contacts = SettingsContactsRepository(app),
            messages = SettingsHelpMessageRepository(app),
            referenceLocations = SettingsReferenceLocationRepository(app),
            locationProvider = FusedLocationProvider(app),
            sender = SmsAlertSender(app)
        ),
        scope = viewModelScope
    )

    val state = controller.state

    private val connectivity = app.getSystemService(ConnectivityManager::class.java)
    private val networkCallback = object : ConnectivityManager.NetworkCallback() {
        override fun onAvailable(network: Network) {
            controller.retryNow()
        }
    }

    init {
        connectivity.registerDefaultNetworkCallback(networkCallback)
    }

    fun onTrigger() = controller.trigger()

    override fun onCleared() {
        connectivity.unregisterNetworkCallback(networkCallback)
        controller.cancel()
    }
}