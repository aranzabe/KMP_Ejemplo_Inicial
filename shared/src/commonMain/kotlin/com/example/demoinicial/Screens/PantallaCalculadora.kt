package com.example.demoinicial.Screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import com.example.demoinicial.CalculadoraViewModel
import com.example.demoinicial.Rutas
import demoinicial.shared.generated.resources.Res
import org.jetbrains.compose.resources.painterResource
import demoinicial.shared.generated.resources.ic_calculadora
import demoinicial.shared.generated.resources.*


@Composable
fun PantallaCalculadora(navController: NavHostController, viewModel: CalculadoraViewModel) {
    val numero1 by viewModel.numero1.collectAsState()
    val numero2 by viewModel.numero2.collectAsState()
    val mensajeError by viewModel.mensajeError.collectAsState()
    val irAResultado by viewModel.irAResultado.collectAsState()

    LaunchedEffect(irAResultado) {
        if (irAResultado) {
            navController.navigate(Rutas.pantallaResultado)
            viewModel.consumirNavegacion()
        }
    }

    if (mensajeError != null) {
        AlertDialog(
            onDismissRequest = { viewModel.limpiarError() },
            confirmButton = {
                Button(onClick = { viewModel.limpiarError() }) {
                    Text("Aceptar")
                }
            },
            title = { Text("Error") },
            text = { Text(mensajeError ?: "") }
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        Image(
            painter = painterResource(
                //Res.drawable.ic_calculadora
                Res.drawable.Gandalf
            ),
            contentDescription = "Icono de calculadora",
            modifier = Modifier
                .height(100.dp),
            contentScale = ContentScale.Fit
        )

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "Calculadora",
            style = MaterialTheme.typography.headlineMedium
        )

        Spacer(modifier = Modifier.height(24.dp))

        OutlinedTextField(
            value = numero1,
            onValueChange = { viewModel.onNumero1Change(it) },
            label = { Text("Número 1") },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(12.dp))

        OutlinedTextField(
            value = numero2,
            onValueChange = { viewModel.onNumero2Change(it) },
            label = { Text("Número 2") },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(24.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Button(onClick = { viewModel.sumar() }, modifier = Modifier.weight(1f)) {
                Text("Sumar")
            }
            Button(onClick = { viewModel.restar() }, modifier = Modifier.weight(1f)) {
                Text("Restar")
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Button(onClick = { viewModel.multiplicar() }, modifier = Modifier.weight(1f)) {
                Text("Multiplicar")
            }
            Button(onClick = { viewModel.dividir() }, modifier = Modifier.weight(1f)) {
                Text("Dividir")
            }
        }
    }
}
