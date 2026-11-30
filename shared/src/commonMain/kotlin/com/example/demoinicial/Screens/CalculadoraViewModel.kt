package com.example.demoinicial

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class CalculadoraViewModel : ViewModel() {

    val TAG = "Fernando"
    private val _numero1 = MutableStateFlow("")
    val numero1: StateFlow<String> = _numero1.asStateFlow()

    private val _numero2 = MutableStateFlow("")
    val numero2: StateFlow<String> = _numero2.asStateFlow()

    private val _resultado = MutableStateFlow("")
    val resultado: StateFlow<String> = _resultado.asStateFlow()

    private val _irAResultado = MutableStateFlow(false)
    val irAResultado: StateFlow<Boolean> = _irAResultado.asStateFlow()

    private val _mensajeError = MutableStateFlow<String?>(null)
    val mensajeError: StateFlow<String?> = _mensajeError.asStateFlow()

    fun onNumero1Change(valor: String) {
        _numero1.value = valor
    }

    fun onNumero2Change(valor: String) {
        _numero2.value = valor
    }

    fun sumar() = operar("Suma") { a, b -> a + b }

    fun restar() = operar("Resta") { a, b -> a - b }

    fun multiplicar() = operar("Multiplicación") { a, b -> a * b }

    fun dividir() {
        val valores = obtenerValores() ?: return
        val (a, b) = valores
        if (b == 0.0) {
            _mensajeError.value = "No se puede dividir por cero"
            return
        }
        mostrarResultado("División", a / b)
    }

    fun limpiarError() {
        _mensajeError.value = null
    }

    fun consumirNavegacion() {
        _irAResultado.value = false
    }

    private fun operar(nombreOperacion: String, operacion: (Double, Double) -> Double) {
        val valores = obtenerValores() ?: return
        val (a, b) = valores
        mostrarResultado(nombreOperacion, operacion(a, b))
    }

    private fun obtenerValores(): Pair<Double, Double>? {
        val n1 = _numero1.value.trim().toDoubleOrNull()
        val n2 = _numero2.value.trim().toDoubleOrNull()

        if (n1 == null || n2 == null) {
            _mensajeError.value = "Introduce dos números válidos"
            return null
        }
        return n1 to n2
    }

    private fun mostrarResultado(nombreOperacion: String, valor: Double) {
        val texto = "$nombreOperacion: ${formatear(valor)}"
        _resultado.value = texto
        registrarLog(TAG, "Operación realizada: $texto")
        _irAResultado.value = true
    }

    private fun formatear(valor: Double): String {
        return if (valor % 1.0 == 0.0) {
            valor.toLong().toString()
        } else {
            valor.toString()
        }
    }
}
