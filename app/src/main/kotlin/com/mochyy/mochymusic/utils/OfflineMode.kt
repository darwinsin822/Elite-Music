// offline mode state shared across playback, lyrics, and any installed catalog backend

package com.mochyy.mochymusic.utils

import com.mochyy.mochymusic.backend.CatalogBackend
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

object OfflineMode {
    private val effective = MutableStateFlow(false)
    val state = effective.asStateFlow()
    val isOn: Boolean get() = effective.value

    fun set(on: Boolean) {
        CatalogBackend.offline = on
        effective.value = on
    }
}
