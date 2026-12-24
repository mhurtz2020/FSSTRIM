package com.draco.mfstrim

import android.app.Application
import androidx.annotation.StringRes
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.draco.mfstrim.data.TrimInterval
import com.draco.mfstrim.data.TrimRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlin.time.Duration.Companion.seconds

sealed interface UiState {
    data object Loading : UiState
    data object NeedsPermission : UiState
    data class Ready(val interval: TrimInterval) : UiState
}

class MainViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = TrimRepository(application)

    /** Android has no callback for `pm grant`, so check until it lands. */
    private val permissionGranted = flow {
        while (!repository.hasPermission()) {
            emit(false)
            delay(1.seconds)
        }
        emit(true)
    }.distinctUntilChanged()

    @OptIn(ExperimentalCoroutinesApi::class)
    val uiState: StateFlow<UiState> = permissionGranted
        .flatMapLatest { granted ->
            if (granted) repository.interval.map { UiState.Ready(it) }
            else flowOf(UiState.NeedsPermission)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), UiState.Loading)

    private val _requestingRoot = MutableStateFlow(false)
    val requestingRoot: StateFlow<Boolean> = _requestingRoot.asStateFlow()

    private val _messages = Channel<Int>(Channel.BUFFERED)

    /** String resources to show once, in a snackbar. */
    val messages = _messages.receiveAsFlow()

    fun setInterval(interval: TrimInterval) {
        viewModelScope.launch {
            if (!repository.setInterval(interval)) showMessage(R.string.write_failed)
        }
    }

    fun grantWithRoot() {
        if (_requestingRoot.value) return
        _requestingRoot.value = true
        viewModelScope.launch {
            try {
                if (!repository.grantWithRoot()) showMessage(R.string.root_failed)
            } finally {
                _requestingRoot.value = false
            }
        }
    }

    fun showMessage(@StringRes message: Int) {
        _messages.trySend(message)
    }
}
