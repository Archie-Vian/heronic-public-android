package ru.axas.heronic.base.compose_items.utils

import android.content.Context
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import android.os.Handler
import android.os.Looper

/**
 * Для проверки интернет соединения.
 *
 * Подробнее [здесь](https://proandroiddev.com/connectivity-network-internet-state-change-on-android-10-and-above-311fb761925)
 *
 * Или [здесь](https://github.com/Edge-Center/android_vod_demo)
 *
 * Пример использования:
 * ```kotlin
 * // Наследуем MainActivity от ConnectivityProvider.ConnectivityStateListener
 * private var hasInternet = false
 *
 * private val connectivityProvider: ConnectivityProvider by lazy {
 *     ConnectivityProvider.createProvider(requireContext())
 * }
 *
 * override fun onCreate(savedInstanceState: Bundle?) {
 *     super.onCreate(savedInstanceState)
 *     connectivityProvider.addListener(this)
 * }
 *
 * override fun onDestroy() {
 *     super.onDestroy()
 *     connectivityProvider.removeListener(this)
 * }
 *
 * override fun onStateChange(state: ConnectivityProvider.NetworkState) {
 *     hasInternet = (state as? ConnectivityProvider.NetworkState.ConnectedState)?.hasInternet
 * }
 * ```
 * */
interface ConnectivityProvider {

    interface ConnectivityStateListener {
        fun onStateChange(state: NetworkState)
    }

    fun addListener(listener: ConnectivityStateListener)

    fun removeListener(listener: ConnectivityStateListener)

    fun getNetworkState(): NetworkState

    sealed class NetworkState {

        data object NotConnectedState : NetworkState()

        sealed class ConnectedState(val hasInternet: Boolean) : NetworkState() {

            data class Connected(val capabilities: NetworkCapabilities) : ConnectedState(
                capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED)
            )
        }
    }

    companion object {

        fun createProvider(context: Context): ConnectivityProvider {
            val connectivityManager = context.getSystemService(ConnectivityManager::class.java)
            return ConnectivityProviderImpl(connectivityManager)
        }
    }
}

class ConnectivityProviderImpl(
    private val connectivityManager: ConnectivityManager
) : ConnectivityProvider {

    private val handler = Handler(Looper.getMainLooper())
    private val listeners = mutableListOf<ConnectivityProvider.ConnectivityStateListener>()
    private var subscribed = false

    private val networkCallback = ConnectivityCallback()

    override fun addListener(listener: ConnectivityProvider.ConnectivityStateListener) {
        listeners.add(listener)
        listener.onStateChange(getNetworkState())
        verifySubscription()
    }

    override fun removeListener(listener: ConnectivityProvider.ConnectivityStateListener) {
        listeners.remove(listener)
        verifySubscription()
    }

    override fun getNetworkState(): ConnectivityProvider.NetworkState {
        val networkCaps =
            connectivityManager.getNetworkCapabilities(connectivityManager.activeNetwork)

        return if (networkCaps != null) {
            ConnectivityProvider.NetworkState.ConnectedState.Connected(networkCaps)
        } else {
            ConnectivityProvider.NetworkState.NotConnectedState
        }
    }

    private fun verifySubscription() {
        if (!subscribed && listeners.isNotEmpty()) {
            subscribe()
            subscribed = true
        } else if (subscribed && listeners.isEmpty()) {
            unsubscribe()
            subscribed = false
        }
    }

    private fun dispatchChange(state: ConnectivityProvider.NetworkState) {
        handler.post {
            for (listener in listeners) {
                listener.onStateChange(state)
            }
        }
    }

    private fun subscribe() {
        connectivityManager.registerDefaultNetworkCallback(networkCallback)
    }

    private fun unsubscribe() {
        connectivityManager.unregisterNetworkCallback(networkCallback)
    }

    private inner class ConnectivityCallback : ConnectivityManager.NetworkCallback() {

        override fun onCapabilitiesChanged(
            network: Network,
            networkCapabilities: NetworkCapabilities
        ) {
            dispatchChange(
                ConnectivityProvider.NetworkState.ConnectedState.Connected(
                    networkCapabilities
                )
            )
        }

        override fun onLost(network: Network) {
            dispatchChange(ConnectivityProvider.NetworkState.NotConnectedState)
        }
    }
}