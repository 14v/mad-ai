package com.example.madai.core.testing.util

import com.example.madai.core.data.util.NetworkMonitor
import kotlinx.coroutines.flow.MutableStateFlow

class TestNetworkMonitor : NetworkMonitor {
    override val isOnline = MutableStateFlow(true)

    fun setConnected(isConnected: Boolean) {
        isOnline.value = isConnected
    }
}
