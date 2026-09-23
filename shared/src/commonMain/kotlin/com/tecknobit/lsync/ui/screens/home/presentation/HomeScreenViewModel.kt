package com.tecknobit.lsync.ui.screens.home.presentation

import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.mutableStateListOf
import androidx.lifecycle.viewModelScope
import com.tecknobit.equinoxcompose.session.viewmodels.EquinoxViewModel
import com.tecknobit.lsync.ui.screens.home.data.LSync
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlin.random.Random
import kotlin.time.Duration.Companion.seconds

class HomeScreenViewModel : EquinoxViewModel(
    snackbarHostState = SnackbarHostState()
) {

    private val _previousLSync = MutableStateFlow(
        value = mutableStateListOf<LSync>()
    )
    val previousLSync = _previousLSync.asStateFlow()

    fun retrievePreviousLSync() {
        viewModelScope.launch {
            delay(1.5.seconds)

            // TODO: RETRIEVE FROM DB
            _previousLSync.value = mutableStateListOf<LSync>().apply {
                addAll(
                    List(Random.nextInt(10)) {
                        LSync(
                            test = "gg $it"
                        )
                    }
                )
            }
        }
    }

}