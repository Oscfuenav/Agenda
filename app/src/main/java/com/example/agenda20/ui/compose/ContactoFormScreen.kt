package com.example.agenda20.ui.compose

import android.util.Patterns
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.agenda20.contacto.Contacto
import com.example.agenda20.ui.theme.MiAgendaTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ContactoFormScreen(
    contactoInicial: Contacto?,
    onGuardar: (Contacto) -> Unit,
    onCancelar: () -> Unit,
    modifier: Modifier = Modifier
) {
    var nombre by rememberSaveable(contactoInicial?.id) { mutableStateOf(contactoInicial?.nombre ?: "") }
    var telefono by rememberSaveable(contactoInicial?.id) { mutableStateOf(contactoInicial?.telefono ?: "") }
    var email by rememberSaveable(contactoInicial?.id) { mutableStateOf(contactoInicial?.email ?: "") }
    var categoria by rememberSaveable(contactoInicial?.id) { mutableStateOf(contactoInicial?.categoria ?: "Otros") }
    var notas by rememberSaveable(contactoInicial?.id) { mutableStateOf(contactoInicial?.notas ?: "") }
    var favorito by rememberSaveable(contactoInicial?.id) { mutableStateOf(contactoInicial?.favorito ?: false) }

    var errorNombre by rememberSaveable { mutableStateOf(false) }
    var errorTelefono by rememberSaveable { mutableStateOf(false) }
    var errorEmail by rememberSaveable { mutableStateOf(false) }

    val categorias = listOf("Amigos", "Trabajo", "Familia", "Otros")
    var menuCategoriaExpanded by rememberSaveable { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (contactoInicial == null || contactoInicial.id.isBlank()) "Nuevo contacto" else "Editar contacto") },
                navigationIcon = {
                    IconButton(onClick = onCancelar) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Atrás")
                    }
                }
            )
        },
        modifier = modifier
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            OutlinedTextField(
                value = nombre,
                onValueChange = {
                    nombre = it
                    errorNombre = false
                },
                label = { Text("Nombre *") },
                isError = errorNombre,
                supportingText = { if (errorNombre) Text("El nombre no puede estar vacío") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = telefono,
                onValueChange = { input ->
                    val soloDigitos = input.filter { it.isDigit() }
                    if (soloDigitos.length <= 9) {
                        telefono = soloDigitos
                        errorTelefono = false
                    }
                },
                label = { Text("Teléfono (9 dígitos) *") },
                isError = errorTelefono,
                supportingText = { if (errorTelefono) Text("El teléfono debe tener 9 dígitos numéricos") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = email,
                onValueChange = {
                    email = it
                    errorEmail = false
                },
                label = { Text("Email (opcional)") },
                isError = errorEmail,
                supportingText = { if (errorEmail) Text("Formato de email no válido") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            // Categoría Dropdown
            ExposedDropdownMenuBox(
                expanded = menuCategoriaExpanded,
                onExpandedChange = { menuCategoriaExpanded = !menuCategoriaExpanded },
                modifier = Modifier.fillMaxWidth()
            ) {
                OutlinedTextField(
                    value = categoria,
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Categoría") },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = menuCategoriaExpanded) },
                    modifier = Modifier
                        .menuAnchor()
                        .fillMaxWidth()
                )
                ExposedDropdownMenu(
                    expanded = menuCategoriaExpanded,
                    onDismissRequest = { menuCategoriaExpanded = false }
                ) {
                    categorias.forEach { op ->
                        DropdownMenuItem(
                            text = { Text(op) },
                            onClick = {
                                categoria = op
                                menuCategoriaExpanded = false
                            }
                        )
                    }
                }
            }

            OutlinedTextField(
                value = notas,
                onValueChange = { notas = it },
                label = { Text("Notas (opcional)") },
                modifier = Modifier.fillMaxWidth(),
                maxLines = 3
            )

            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Checkbox(
                    checked = favorito,
                    onCheckedChange = { favorito = it }
                )
                Text("Marcar como favorito")
            }

            Spacer(Modifier.height(12.dp))

            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Button(
                    onClick = {
                        val nombreLimpio = nombre.trim()
                        val telLimpio = telefono.trim()
                        val emailLimpio = email.trim()

                        val esNombreValido = nombreLimpio.isNotBlank()
                        val esTelValido = telLimpio.length == 9 && telLimpio.all { it.isDigit() }
                        val esEmailValido = emailLimpio.isEmpty() || Patterns.EMAIL_ADDRESS.matcher(emailLimpio).matches()

                        errorNombre = !esNombreValido
                        errorTelefono = !esTelValido
                        errorEmail = !esEmailValido

                        if (esNombreValido && esTelValido && esEmailValido) {
                            val contactoGuardado = Contacto(
                                id = contactoInicial?.id ?: "",
                                nombre = nombreLimpio,
                                telefono = telLimpio,
                                email = if (emailLimpio.isEmpty()) null else emailLimpio,
                                categoria = categoria,
                                favorito = favorito,
                                notas = if (notas.trim().isEmpty()) null else notas.trim()
                            )
                            onGuardar(contactoGuardado)
                        }
                    },
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Guardar")
                }

                OutlinedButton(
                    onClick = onCancelar,
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Cancelar")
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun ContactoFormScreenPreview() {
    MiAgendaTheme {
        ContactoFormScreen(
            contactoInicial = null,
            onGuardar = {},
            onCancelar = {}
        )
    }
}
