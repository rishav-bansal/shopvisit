package com.rishav.shopvisit.ui.logvisit

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.rishav.shopvisit.domain.model.VisitOutcome
import com.rishav.shopvisit.domain.usecase.SaveVisit
import com.rishav.shopvisit.domain.usecase.SaveVisitResult
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class LogVisitViewModel(
    private val saveVisit: SaveVisit,
    private val savedState: SavedStateHandle
) : ViewModel() {

    private val _state = MutableStateFlow(restoreDraft())
    val state: StateFlow<LogVisitUiState> = _state.asStateFlow()

    private val effectChannel = Channel<LogVisitEffect>(Channel.BUFFERED)
    val effects: Flow<LogVisitEffect> = effectChannel.receiveAsFlow()

    fun onIntent(intent: LogVisitIntent) {
        when (intent) {
            is LogVisitIntent.ShopNameChanged -> {
                savedState[SHOP_NAME] = intent.value
                _state.update { it.copy(shopName = intent.value, error = null) }
            }
            is LogVisitIntent.OutcomeChanged -> {
                savedState[OUTCOME] = intent.value.name
                _state.update { it.copy(outcome = intent.value) }
            }
            is LogVisitIntent.NoteChanged -> {
                val note = intent.value.take(LogVisitUiState.NOTE_MAX_LENGTH)
                savedState[NOTE] = note
                _state.update { it.copy(note = note, error = null) }
            }
            LogVisitIntent.Save -> save()
        }
    }

    private fun save() {
        val current = _state.value
        if (current.isSaving) return
        _state.update { it.copy(isSaving = true, error = null) }

        viewModelScope.launch {
            when (saveVisit(current.shopName, current.outcome, current.note)) {
                is SaveVisitResult.Saved -> {
                    clearDraft()
                    _state.value = LogVisitUiState()
                    effectChannel.send(LogVisitEffect.VisitSaved)
                }
                SaveVisitResult.MissingShopName -> showError(LogVisitError.MissingShopName)
                is SaveVisitResult.Failed -> showError(LogVisitError.SaveFailed)
            }
        }
    }

    private fun showError(error: LogVisitError) {
        _state.update { it.copy(isSaving = false, error = error) }
    }

    private fun restoreDraft() = LogVisitUiState(
        shopName = savedState[SHOP_NAME] ?: "",
        outcome = savedState.get<String>(OUTCOME)
            ?.let { name -> VisitOutcome.entries.firstOrNull { it.name == name } }
            ?: VisitOutcome.ORDER_PLACED,
        note = savedState[NOTE] ?: ""
    )

    private fun clearDraft() {
        savedState.remove<String>(SHOP_NAME)
        savedState.remove<String>(OUTCOME)
        savedState.remove<String>(NOTE)
    }

    private companion object {
        const val SHOP_NAME = "shopName"
        const val OUTCOME = "outcome"
        const val NOTE = "note"
    }
}
