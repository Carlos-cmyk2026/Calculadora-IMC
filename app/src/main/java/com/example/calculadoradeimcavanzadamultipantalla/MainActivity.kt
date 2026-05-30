package com.example.calculadoradeimcavanzadamultipantalla

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.calculadoradeimcavanzadamultipantalla.ui.theme.CalculadoraDeIMCAvanzadaMultipantallaTheme
import java.util.Locale

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {

            CalculadoraDeIMCAvanzadaMultipantallaTheme {

                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {

                    AppNavigation()

                }
            }
        }
    }
}

@Composable
fun AppNavigation() {

    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = "inicio"
    ) {

        composable("inicio") {

            PantallaIngreso(navController)

        }

        composable(
            route = "resultado/{nombre}/{imc}",
            arguments = listOf(

                navArgument("nombre") {
                    type = NavType.StringType
                },

                navArgument("imc") {
                    type = NavType.FloatType
                }
            )

        ) { backStackEntry ->

            val nombre =
                backStackEntry.arguments?.getString("nombre") ?: "Usuario"

            val imc =
                backStackEntry.arguments?.getFloat("imc") ?: 0f

            PantallaResultado(
                nombre = nombre,
                imc = imc,
                navController = navController
            )
        }
    }
}

@Composable
fun PantallaIngreso(navController: NavController) {

    var nombre by remember {
        mutableStateOf("")
    }

    var peso by remember {
        mutableStateOf("")
    }

    var altura by remember {
        mutableStateOf("")
    }

    var error by remember {
        mutableStateOf(false)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp),

        horizontalAlignment = Alignment.CenterHorizontally,

        verticalArrangement = Arrangement.Center
    ) {

        Text(
            text = "Calculadora IMC",
            fontSize = 30.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(30.dp))

        OutlinedTextField(
            value = nombre,

            onValueChange = {
                nombre = it
            },

            label = {
                Text("Nombre")
            },

            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(15.dp))

        OutlinedTextField(
            value = peso,

            onValueChange = {
                peso = it
            },

            label = {
                Text("Peso en kg")
            },

            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(15.dp))

        OutlinedTextField(
            value = altura,

            onValueChange = {
                altura = it
            },

            label = {
                Text("Altura en metros")
            },

            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(20.dp))

        if (error) {

            Text(
                text = "Por favor, ingresa valores válidos",
                color = Color.Red,
                fontSize = 16.sp
            )

            Spacer(modifier = Modifier.height(15.dp))
        }

        Row {

            Button(

                onClick = {

                    val pesoDouble = peso.toDoubleOrNull()
                    val alturaDouble = altura.toDoubleOrNull()

                    if (
                        pesoDouble != null &&
                        alturaDouble != null &&
                        pesoDouble > 0 &&
                        alturaDouble > 0
                    ) {

                        error = false

                        val imc =
                            pesoDouble / (alturaDouble * alturaDouble)

                        navController.navigate(
                            "resultado/${nombre}/${imc.toFloat()}"
                        )

                    } else {

                        error = true

                    }
                }

            ) {

                Text("Calcular")

            }

            Spacer(modifier = Modifier.width(15.dp))

            Button(

                onClick = {

                    nombre = ""
                    peso = ""
                    altura = ""
                    error = false

                }

            ) {

                Text("Limpiar")

            }
        }
    }
}

@Composable
fun PantallaResultado(
    nombre: String,
    imc: Float,
    navController: NavController
) {

    val categoria: String
    val colorCategoria: Color

    when {

        imc < 18.5f -> {

            categoria = "Bajo peso"
            colorCategoria = Color.Red

        }

        imc in 18.5f..24.9f -> {

            categoria = "Peso normal"
            colorCategoria = Color.Green

        }

        imc in 25.0f..29.9f -> {

            categoria = "Sobrepeso"
            colorCategoria = Color(0xFFFF9800)

        }

        else -> {

            categoria = "Obesidad"
            colorCategoria = Color.Red

        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp),

        horizontalAlignment = Alignment.CenterHorizontally,

        verticalArrangement = Arrangement.Center
    ) {

        Text(
            text = "Resultado IMC",
            fontSize = 32.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(30.dp))

        Text(
            text = "Hola $nombre, tu resultado es:",
            fontSize = 22.sp
        )

        Spacer(modifier = Modifier.height(20.dp))

        Text(
            text = String.format(Locale.US, "%.1f", imc),
            fontSize = 45.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(20.dp))

        Text(
            text = categoria,
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold,
            color = colorCategoria
        )

        Spacer(modifier = Modifier.height(35.dp))

        Button(

            onClick = {

                navController.popBackStack()

            }

        ) {

            Text("Volver")

        }
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun PreviewPantallaIngreso() {

    CalculadoraDeIMCAvanzadaMultipantallaTheme {

        PantallaIngreso(
            navController = rememberNavController()
        )

    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun PreviewPantallaResultado() {

    CalculadoraDeIMCAvanzadaMultipantallaTheme {

        PantallaResultado(
            nombre = "Jamil",
            imc = 24.5f,
            navController = rememberNavController()
        )

    }
}