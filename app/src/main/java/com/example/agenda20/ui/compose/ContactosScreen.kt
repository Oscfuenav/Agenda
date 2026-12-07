package com.example.agenda20.ui.compose

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.agenda20.contacto.Contacto
import com.example.agenda20.ui.theme.MiAgendaTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ContactosScreen(
    contactos: List<Contacto>,
    cargando: Boolean,
    errorMsg: String?,
    textoBusqueda: String,
    soloFavoritos: Boolean,
    ultimoContacto: String,
    onTextoBusquedaChange: (String) -> Unit,
    onSoloFavoritosChange: (Boolean) -> Unit,
    onContactoClick: (Contacto) -> Unit,
    onContactoDoubleClick: (Contacto) -> Unit,
    onContactoLongClick: (Contacto) -> Unit,
    onEmailClick: (Contacto) -> Unit,
    onAddClick: () -> Unit,
    onAjustesClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Agenda") },
                actions = {
                    IconButton(onClick = onAjustesClick) {
                        Icon(Icons.Default.Settings, contentDescription = "Ajustes")
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = onAddClick) {
                Icon(Icons.Default.Add, contentDescription = "Añadir contacto")
            }
        },
        modifier = modifier
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp)
        ) {
            // Campo de búsqueda por nombre
            OutlinedTextField(
                value = textoBusqueda,
                onValueChange = onTextoBusquedaChange,
                label = { Text("Buscar por nombre...") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Buscar") },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp)
            )

            // Switch Solo Favoritos
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp)
            ) {
                Text(
                    text = "Solo favoritos",
                    style = MaterialTheme.typography.bodyLarge,
                    modifier = Modifier.weight(1f)
                )
                Switch(
                    checked = soloFavoritos,
                    onCheckedChange = onSoloFavoritosChange
                )
            }

            Spacer(Modifier.height(8.dp))

            when {
                cargando -> {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator()
                    }
                }
                errorMsg != null -> {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = errorMsg,
                            color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.bodyLarge
                        )
                    }
                }
                contactos.isEmpty() -> {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "No hay contactos para mostrar",
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f)
                        )
                    }
                }
                else -> {
                    LazyColumn(modifier = Modifier.fillMaxSize()) {
                        item {
                            CabeceraAgenda(
                                total = contactos.size,
                                ultimoContacto = ultimoContacto
                            )
                        }

                        items(
                            items = contactos,
                            key = { it.id }
                        ) { contacto ->
                            ContactoItem(
                                contacto = contacto,
                                onClick = onContactoClick,
                                onDoubleClick = onContactoDoubleClick,
                                onLongClick = onContactoLongClick,
                                onEmailClick = onEmailClick
                            )
                        }
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun ContactosScreenPreview() {
    MiAgendaTheme {
        ContactosScreen(
            contactos = listOf(
                Contacto(id = "1", nombre = "Ana García", telefono = "611223344", favorito = true),
                Contacto(id = "2", nombre = "Carlos López", telefono = "655443322")
            ),
            cargando = false,
            errorMsg = null,
            textoBusqueda = "",
            soloFavoritos = false,
            ultimoContacto = "Ana García",
            onTextoBusquedaChange = {},
            onSoloFavoritosChange = {},
            onContactoClick = {},
            onContactoDoubleClick = {},
            onContactoLongClick = {},
            onEmailClick = {},
            onAddClick = {},
            onAjustesClick = {}
        )
    }
}
