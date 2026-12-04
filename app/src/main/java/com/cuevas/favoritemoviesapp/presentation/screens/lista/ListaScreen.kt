package com.cuevas.favoritemoviesapp.presentation.screens.lista

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.cuevas.favoritemoviesapp.presentation.components.PeliculaCard

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ListaScreen(
    onPeliculaClick: (Int) -> Unit,
    onAgregarClick: () -> Unit,
    viewModel: ListaViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(title = { Text("Lista de Películas") })
        },
        floatingActionButton = {
            FloatingActionButton(onClick = onAgregarClick, containerColor = Color(61, 133, 85)) {
                Icon(
                    Icons.Filled.Add,
                    contentDescription = "Agregar película",
                    tint = Color.White
                )
            }
        }
    ) { padding ->
        Column(modifier = Modifier.padding(padding)) {
            OutlinedTextField(
                value = uiState.busqueda,
                onValueChange = { viewModel.onBusquedaChanged(it) },
                label = { Text("Buscar película") },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            )

            LazyColumn {
                items(uiState.peliculasConEstado, key = { it.pelicula.id }) { peliculaConEstado ->
                    PeliculaCard(
                        pelicula = peliculaConEstado.pelicula,
                        estadoTexto = peliculaConEstado.estadoTexto,
                        onClick = { onPeliculaClick(peliculaConEstado.pelicula.id) }
                    )
                }
            }
        }
    }
}
