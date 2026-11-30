package com.example.demoinicial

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
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.demoinicial.Screens.PantallaCalculadora
import com.example.demoinicial.Screens.PantallaResultado

@Composable
@Preview
fun App() {
    MaterialTheme {
        Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
            val navController = rememberNavController()
            val calculadoraViewModel: CalculadoraViewModel = viewModel { CalculadoraViewModel() }

            NavHost(
                navController = navController,
                startDestination = Rutas.pantallaCalculadora,
                modifier = Modifier.padding(innerPadding)
            ) {
                composable(Rutas.pantallaCalculadora) {
                    PantallaCalculadora(
                        navController = navController,
                        viewModel = calculadoraViewModel
                    )
                }
                composable(Rutas.pantallaResultado) {
                    PantallaResultado(
                        navController = navController,
                        viewModel = calculadoraViewModel
                    )
                }
            }
        }
    }
}

