package com.example.demoinicial

import android.os.Build
import android.util.Log

class AndroidPlatform : Platform {
    override val name: String = "Android ${Build.VERSION.SDK_INT}"
}

actual fun getPlatform(): Platform = AndroidPlatform()

actual fun registrarLog(tag: String, mensaje: String) {
    Log.d(tag, mensaje)
}
