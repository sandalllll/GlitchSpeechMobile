package com.insigni.glitchspeechmobile.ui

import android.util.Log
import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import androidx.lifecycle.viewModelScope
import com.insigni.glitchspeechmobile.network.MessagesEmitter
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.lang.Integer.parseInt

class ChatScreenViewModel : ViewModel() {
    private val _uiState = MutableStateFlow(ChatScreenUiState())
    val uiState: StateFlow<ChatScreenUiState> = _uiState

    private var goDeep = false

    private var username = ""

    init {
        startMonitoring()
    }

    private fun addMessage(name: String, msg: String) {
        val written = _uiState.value.messages
        val st = ChatScreenUiState()
        st.messages = written.substring(written.indexOf('\n')+1) + "\n<" + name + "> " + msg
        _uiState.value = st
    }

    private fun addErrorMessage(msg: String?) {
        val written = _uiState.value.messages
        val st = ChatScreenUiState()
        st.messages = written.substring(written.indexOf('\n')+1) +
                "\n[ERROR] " + (msg  ?: "Empty null error. IDK what's happened :(.")
        _uiState.value = st
    }

    private fun startMonitoring() {
        viewModelScope.launch {
            MessagesEmitter.observeSocketData(checkIntervalMs = 500L).collect { result ->
                result.onSuccess { message: Pair<String, String> ->
                    addMessage(message.first, message.second)
                }.onFailure { error ->
                    addErrorMessage(error.message)
                }
            }
        }
    }

    fun writeMessage(msg: String) {
        if (MessagesEmitter.isConnected.value) {
            if (msg.isBlank())
                return
            MessagesEmitter.sendMessage(msg)
            addMessage(username, msg)
        }
        else {
            try {
                val confParts = msg.split(' ', '\t').filter { it.isNotBlank() }
                if (confParts.size != 4)
                    throw Exception("Arguments count incorrect.")
                var port : Int
                try {
                    port = parseInt(confParts[1])
                }
                catch (e : NumberFormatException) {
                    throw Exception("Port argument is incorrect.")
                }
                if (confParts[2].length != 6)
                    throw Exception("Name length is incorrect.")
                if (confParts[3].length != 10)
                    throw Exception("Password length is incorrect.")
                username = confParts[2]
                MessagesEmitter.connect(confParts[0], port, username, confParts[3])
            }
            catch (e : Exception) {
                addErrorMessage(e.message)
            }
        }
    }

    fun GoDeepSet() {
        goDeep = true
    }

    fun GoDeepTestNSet() : Boolean {
        val t = goDeep
        goDeep = false
        return t
    }
}