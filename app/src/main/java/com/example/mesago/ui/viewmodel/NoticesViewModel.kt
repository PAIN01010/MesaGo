package com.example.mesago.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.mesago.data.local.MesaGoDatabase
import com.example.mesago.data.local.MenuNotice
import com.example.mesago.data.model.User
import com.example.mesago.data.repository.PreferencesRepository
import com.example.mesago.data.repository.TastyRepository
import com.example.mesago.data.repository.UserRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import java.io.IOException
import javax.inject.Inject
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class NoticesUiState(
    val loading: Boolean = true,
    val enabled: Boolean = true,
    val user: User? = null,
    val notices: List<MenuNotice> = emptyList(),
    val tastyNames: Map<Int, String> = emptyMap(),
    val readThrough: Long = 0,
    val error: Boolean = false
)

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class NoticesViewModel @Inject constructor(
    database: MesaGoDatabase,
    users: UserRepository,
    private val preferences: PreferencesRepository,
    tastyRepository: TastyRepository
) : ViewModel() {
    private val writeError = MutableStateFlow(false)
    val state = users.getCurrentUser().flatMapLatest { user ->
        if (user == null) return@flatMapLatest flowOf(NoticesUiState(loading = false))
        combine(
            database.notices().observe(user.tastyId),
            preferences.preferences,
            preferences.readNoticeThrough(user.id),
            tastyRepository.getTastys(),
            writeError
        ) { notices, settings, readThrough, tastys, error ->
            NoticesUiState(false, settings.notificaciones, user, notices,
                tastys.associate { it.id to it.nombre }, readThrough, error)
        }
    }.catch { emit(NoticesUiState(loading = false, error = true)) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), NoticesUiState())

    fun markAllRead() {
        val current = state.value
        val user = current.user ?: return
        val latest = current.notices.firstOrNull() ?: return
        viewModelScope.launch {
            try {
                preferences.markNoticesRead(user.id, latest.id)
                writeError.value = false
            } catch (_: IOException) {
                writeError.value = true
            }
        }
    }
}
