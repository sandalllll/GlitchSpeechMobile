package com.insigni.glitchspeechmobile.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.foundation.text.input.setTextAndPlaceCursorAtEnd
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel

@Composable
fun ChatScreen(innerPadding: PaddingValues, chatScreenViewModel: ChatScreenViewModel = viewModel()) {
    val charScreenUiState = chatScreenViewModel.uiState.collectAsState()
    Column(
        modifier = Modifier.padding(innerPadding)
    ) {
        Text(text = charScreenUiState.value.messages)
        val messageTextFieldState = rememberTextFieldState()
        Row() {
            TextField(
                state = messageTextFieldState
            )
            Button(
                onClick = {
                    val str = messageTextFieldState.text.toString()
                    messageTextFieldState.setTextAndPlaceCursorAtEnd("")
                    chatScreenViewModel.writeMessage(str)
                }
            ) {
                Text(text = ">")
            }
        }
    }
}