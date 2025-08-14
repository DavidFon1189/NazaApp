package com.example.appnazaprueba

import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import coil.compose.AsyncImage
import com.example.appnazaprueba.ui.theme.AppNazaPruebaTheme
import com.google.gson.Gson
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            AppNazaPruebaTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    AppBodyNasa(innerPadding)
                }
            }
        }
    }
}

@Composable
fun AppBodyNasa(
    paddingValues: PaddingValues,
    userViewModel: NazaViewModel = hiltViewModel()
) {
    LaunchedEffect(Unit) {
        userViewModel.getNazaDate()
    }

    val nazaResponseSuccess by userViewModel.nazaResponseSuccess.observeAsState()
    val isLoading by userViewModel.isLoading.observeAsState(false)
    val userError by userViewModel.errorResponse.observeAsState()
    val userServerError by userViewModel.errorServerResponse.observeAsState()
    var errorResponse by remember { mutableStateOf("") }
    var imagen by remember { mutableStateOf("") }
    var titulo by remember { mutableStateOf("") }
    var explicacion by remember { mutableStateOf("") }

    if (isLoading) {
        AnimationLoader()
    } else {
        LaunchedEffect(Unit) {
            if (nazaResponseSuccess?.body() != null) {
                val gson = Gson()
                val json = gson.toJson(nazaResponseSuccess?.body());
                Log.d("NAZATAG", json)
                imagen = nazaResponseSuccess?.body()!![0].url
                titulo = nazaResponseSuccess?.body()!![0].title
                explicacion = nazaResponseSuccess?.body()!![0].explanation
                /*clients.result.forEach{ client ->
                    Log.d("ClientTAG", client.toString())
                }*/
            } else {
                errorResponse = if (userError != null) {
                    userError.toString()
                } else {
                    userServerError.toString()
                }
                titulo = errorResponse
            }
        }
    }

    if (nazaResponseSuccess?.body() != null) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center

        ) {
            Text(text = "Bienvenidos a la Naza",
                fontSize = 16.sp,
                fontWeight = FontWeight.ExtraBold,
                modifier = Modifier
                    .padding(20.dp))
            AsyncImage(
                model = imagen,
                contentDescription = "Imagen aleatoria Naza",
                modifier = Modifier
                    .size(200.dp)
                    .align(Alignment.CenterHorizontally)

            )

            Text(text = titulo, fontSize = 20.sp,
                fontWeight = FontWeight.ExtraBold)

            Text(text = explicacion,
                fontSize = 16.sp,
                modifier = Modifier
                    .padding(20.dp))

        }
    }

}

