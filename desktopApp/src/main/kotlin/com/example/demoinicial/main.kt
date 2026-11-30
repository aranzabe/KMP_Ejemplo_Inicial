package com.example.demoinicial

import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application

fun main() = application {
    Window(
        onCloseRequest = ::exitApplication,
        title = "Ejemplo inicial de calculadora",
    ) {
        App()
    }
}