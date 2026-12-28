package com.osint.breachshield.gateway.ui.components

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.osint.breachshield.gateway.data.api.BreachShieldApi
import com.osint.breachshield.gateway.data.api.ShieldChatHistoryItem
import com.osint.breachshield.gateway.data.api.ShieldExecuteRequest
import com.osint.breachshield.gateway.data.api.ShieldChatRequest
import com.osint.breachshield.gateway.data.api.ShieldSuggestedAction
import com.osint.breachshield.gateway.data.prefs.PreferenceManager
import com.osint.breachshield.gateway.util.NetworkErrorParser
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class ShieldUiMessage(
    val text: String,
    val isUser: Boolean,
    val modelBadge: String? = null,
    val actions: List<ShieldSuggestedAction> = emptyList()
)

@HiltViewModel
class ShieldViewModel @Inject constructor(
    private val api: BreachShieldApi,
    private val preferenceManager: PreferenceManager
) : ViewModel() {

    private val _messages = MutableStateFlow(
        listOf(
            ShieldUiMessage(
                text = "Shield SOC Copilot connected. Ask for live server diagnostics, active session triage, SIM relay health, or one-tap remediations.",
                isUser = false,
                modelBadge = "LIVE TELEMETRY"
            )
        )
    )
    val messages = _messages.asStateFlow()

    private val _isThinking = MutableStateFlow(false)
    val isThinking = _isThinking.asStateFlow()

    private val _engineLabel = MutableStateFlow("LIVE TELEMETRY")
    val engineLabel = _engineLabel.asStateFlow()

    fun sendQuery(rawQuestion: String) {
        val question = rawQuestion.trim()
        if (question.isBlank() || _isThinking.value) return

        val historySnapshot = _messages.value.takeLast(6).map {
            ShieldChatHistoryItem(text = it.text, isUser = it.isUser)
        }
        _messages.value = _messages.value + ShieldUiMessage(text = question, isUser = true)

        val token = preferenceManager.getAdminToken()
        if (token.isNullOrBlank()) {
            _messages.value = _messages.value + ShieldUiMessage(
                text = "Admin authentication token is required for live server diagnostics.",
                isUser = false
            )
            return
        }

        viewModelScope.launch {
            _isThinking.value = true
            try {
                val res = api.askShieldCopilot(
                    token = "Bearer $token",
                    request = ShieldChatRequest(message = question, history = historySnapshot)
                )
                val engine = res.modelUsed?.uppercase()?.replace("OLLAMA:", "") ?: "LIVE TELEMETRY"
                _engineLabel.value = engine
                val replyText = res.reply ?: res.error ?: "No response from SOC Copilot."
                _messages.value = _messages.value + ShieldUiMessage(
                    text = replyText,
                    isUser = false,
                    modelBadge = engine,
                    actions = res.suggestedActions
                )
            } catch (e: Exception) {
                _messages.value = _messages.value + ShieldUiMessage(
                    text = "Backend diagnostic unavailable: ${NetworkErrorParser.parse(e)}",
                    isUser = false
                )
            } finally {
                _isThinking.value = false
            }
        }
    }

    fun executeAction(action: ShieldSuggestedAction, onSuccessRefresh: () -> Unit = {}) {
        val token = preferenceManager.getAdminToken() ?: return
        viewModelScope.launch {
            _isThinking.value = true
            try {
                val res = api.executeShieldAction(
                    token = "Bearer $token",
                    request = ShieldExecuteRequest(actionType = action.actionType, target = action.target)
                )
                val statusMsg = res.message ?: res.error ?: "Executed ${action.label}."
                _messages.value = _messages.value + ShieldUiMessage(
                    text = if (res.success) "✓ Executed: $statusMsg" else "⚠ ${res.error ?: statusMsg}",
                    isUser = false,
                    modelBadge = "ACTION EXECUTED"
                )
                if (res.success) onSuccessRefresh()
            } catch (e: Exception) {
                _messages.value = _messages.value + ShieldUiMessage(
                    text = "Action failed: ${NetworkErrorParser.parse(e)}",
                    isUser = false
                )
            } finally {
                _isThinking.value = false
            }
        }
    }
}
