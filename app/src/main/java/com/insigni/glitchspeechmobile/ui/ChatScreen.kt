package com.insigni.glitchspeechmobile.ui

import android.content.Context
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
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.rememberNavController
import androidx.navigation.compose.composable
import androidx.compose.ui.res.stringResource
import com.insigni.glitchspeechmobile.R
import com.insigni.glitchspeechmobile.cache.Cache
import androidx.compose.foundation.text.input.TextFieldState

enum class GliSpeScreen(val title: Int) {
    Main(title = 0),
    Shortcut(title = 1),
}

fun TextFieldState.setText(value: String) {
    edit {
        replace(0, length, value)
    }
}

@Composable
fun ChatScreen(
    innerPadding: PaddingValues,
    cntxt: Context,
    chatScreenViewModel: ChatScreenViewModel = viewModel(),
    navController : NavHostController = rememberNavController()
) {
    val charScreenUiState = chatScreenViewModel.uiState.collectAsState()
    val messageTextFieldState = rememberTextFieldState()
    val hostname = rememberTextFieldState()
    val port = rememberTextFieldState()
    val username = rememberTextFieldState()
    val password = rememberTextFieldState()
    NavHost(
        navController = navController,
        startDestination = GliSpeScreen.Main.name,
        modifier = Modifier.padding(innerPadding),
    ) {
        composable(route = GliSpeScreen.Main.name) {
            Column() {
                Text(text = charScreenUiState.value.messages)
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
                Button(
                    onClick = {
                        navController.navigate(GliSpeScreen.Shortcut.name)
                        val data = Cache.readFromCache(cntxt)
                        hostname.setText(data.ip)
                        port.setText(data.port)
                        username.setText(data.username)
                        password.setText(data.password)
                    },
                ) {
                    Text(stringResource(R.string.Shortcut))
                }
            }
        }
        composable(route = GliSpeScreen.Shortcut.name) {
            Column() {
                Text(stringResource(R.string.hostname))
                TextField(
                    state = hostname
                )
                Text(stringResource(R.string.port))
                TextField(
                    state = port
                )
                Text(stringResource(R.string.username))
                TextField(
                    state = username
                )
                Text(stringResource(R.string.password))
                TextField(
                    state = password
                )
                Row() {
                    Button(
                        onClick = {
                            navController.navigateUp()
                        },
                    ) {
                        Text(stringResource(R.string.back))
                    }
                    Button(
                        onClick = {
                            val cd = Cache.CacheData(hostname.text.toString(), port.text.toString(), username.text.toString(), password.text.toString())
                            Cache.saveToCache(cntxt, cd)
                            messageTextFieldState.setTextAndPlaceCursorAtEnd(cd.ip + " " +
                                    cd.port + " " + cd.username + " " + cd.password)
                            navController.navigateUp()
                        },
                    ) {
                        Text(stringResource(R.string.ok))
                    }
                }
            }
        }
    }
}