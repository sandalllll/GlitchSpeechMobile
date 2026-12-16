package com.insigni.glitchspeechmobile.cache
import android.content.Context
import java.io.File

object Cache {
    class CacheData(val ip : String, val port : String, val username : String, val password : String)

    fun readFromCache(context: Context) : CacheData {
        var ip = ""
        var port = ""
        var username = ""
        var password = ""

        var file = File(context.cacheDir, "ip")
        if (file.exists()) {
            ip = file.readText()
        }
        file = File(context.cacheDir, "port")
        if (file.exists()) {
            port = file.readText()
        }
        file = File(context.cacheDir, "username")
        if (file.exists()) {
            username = file.readText()
        }
        file = File(context.cacheDir, "password")
        if (file.exists()) {
            password = file.readText()
        }
        return CacheData(ip, port, username, password)
    }

    fun saveToCache(context: Context, cacheData : CacheData) {
        var file = File(context.cacheDir, "ip")
        file.writeText(cacheData.ip)
        file = File(context.cacheDir, "port")
        file.writeText(cacheData.port)
        file = File(context.cacheDir, "username")
        file.writeText(cacheData.username)
        file = File(context.cacheDir, "password")
        file.writeText(cacheData.password)
    }
}