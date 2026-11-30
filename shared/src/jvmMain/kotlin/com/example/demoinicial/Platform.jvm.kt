package com.example.demoinicial

class JVMPlatform: Platform {
    override val name: String = "Java ${System.getProperty("java.version")}"
}

actual fun getPlatform(): Platform = JVMPlatform()

actual fun registrarLog(tag: String, mensaje: String) {
    println("[$tag] $mensaje")
}