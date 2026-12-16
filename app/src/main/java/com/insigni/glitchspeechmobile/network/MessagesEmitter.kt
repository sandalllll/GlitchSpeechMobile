package com.insigni.glitchspeechmobile.network

import android.util.Log
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.channels.Channel
import java.nio.channels.SocketChannel
import java.io.IOException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.flow.flowOn
import java.nio.ByteBuffer
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import java.net.InetSocketAddress
import kotlin.time.Duration.Companion.milliseconds
import java.nio.charset.StandardCharsets

object MessagesEmitter {
    private class ConnectMessage(val needed : Boolean, val ip : String, val port : Int, val username : String, val password : String)
    private val _isConnected = MutableStateFlow(false)
    val isConnected : StateFlow<Boolean> = _isConnected
    private val connectFlow = MutableStateFlow<ConnectMessage>(ConnectMessage(false, "", 0, "", ""))
    private val messagesChannel = Channel<String>(Channel.BUFFERED)
    private var serverConnection : SocketChannel? = null

    fun observeSocketData(checkIntervalMs: Long = 2000L): Flow<Result<Pair<String, String>>> =
    flow {
        val buffer : ByteBuffer = ByteBuffer.allocate(64);
        while (currentCoroutineContext().isActive) {
            if (_isConnected.value == (serverConnection == null))
                _isConnected.value = serverConnection != null
            if (!_isConnected.value && connectFlow.value.needed) {
                val conMsg = connectFlow.value
                connectFlow.value = ConnectMessage(false, "", 0, "", "")
                var sc : SocketChannel
                try {
                    sc = SocketChannel.open()
                } catch (e: IOException) {
                    emit(Result.failure(IOException("Failed to init client socket.")))
                    return@flow
                }
                try {sc.configureBlocking(true);} catch (_:IOException) {}
                try
                {
                    sc.socket().connect(InetSocketAddress(conMsg.ip, conMsg.port), 4000);
                }
                catch (e:Exception)
                {
                    emit(Result.failure(IOException("IP or PORT is unreachable or does not exist. " + (e.message?: ""))))
                    return@flow
                }
                try {sc.configureBlocking(false);} catch (_:IOException) {}

                val binData = ByteArray(16)
                System.arraycopy(conMsg.username.toByteArray(StandardCharsets.UTF_8),
                    0, binData, 0, 6);
                System.arraycopy(conMsg.password.toByteArray(StandardCharsets.UTF_8),
                    0, binData, 6, 10);
                buffer.put(binData);
                buffer.flip();
                try
                {
                    sc.write(buffer);
                }
                catch (_:Exception)
                {
                    emit(Result.failure(IOException("Failed to connect.")))
                    buffer.clear();
                    continue;
                }
                buffer.clear();

                serverConnection = sc
                _isConnected.value = true
            }

            while (true) {
                val message = messagesChannel.tryReceive().getOrNull() ?: break
                val sc = serverConnection
                if (sc != null) {
                    buffer.put(message.take(58).toByteArray(StandardCharsets.UTF_8));
                    buffer.flip();
                    try
                    {
                        sc.write(buffer);
                    }
                    catch (_:IOException)
                    {
                        buffer.clear();
                        _isConnected.value = false;
                        serverConnection = null
                        emit(Result.failure(IOException("Disconnected or password is incorrect.")))
                        continue;
                    }
                    buffer.clear();
                }
            }

            val sc = serverConnection
            if (sc != null)
            {
                while (true)
                {
                    try
                    {
                        val readed = sc.read(buffer);
                        if (readed == 0)
                        {
                            buffer.clear();
                            break;
                        }
                        if (readed == -1) throw IOException();
                    }
                    catch (_:IOException)
                    {
                        buffer.clear();
                        _isConnected.value = false;
                        serverConnection = null
                        emit(Result.failure(IOException("Disconnected or password is incorrect.")))
                        break;
                    }
                    buffer.flip();
                    val dataBin = ByteArray(buffer.limit()); buffer.get(dataBin);
                    buffer.clear();
                    emit(Result.success(
                        Pair<String, String>(
                            String(dataBin.copyOfRange(0, 6), StandardCharsets.UTF_8),
                            String(dataBin.copyOfRange(6, dataBin.size), StandardCharsets.UTF_8)
                        )
                    ))
                }
            }

            delay(checkIntervalMs.milliseconds)
        }
    }.flowOn(Dispatchers.IO)

    fun connect(ip: String, port: Int, username: String, password: String) {
        connectFlow.value = ConnectMessage(true, ip, port, username, password)
    }
    fun sendMessage(msg: String) {
        messagesChannel.trySend(msg)
    }
}