package com.example.agenda20

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.example.agenda20.contacto.Contacto
import com.example.agenda20.ui.compose.ContactosScreen
import com.example.agenda20.ui.theme.MiAgendaTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class ContactosScreenTest {

    @get:Rule
    val composeRule = createComposeRule()

    private val contactoPrueba = Contacto(
        id = "1",
        nombre = "Ana García",
        telefono = "611223344",
        email = "ana@ejemplo.com",
        categoria = "Amigos",
        favorito = true
    )

    @Test
    fun conContactos_muestraNombres() {
        composeRule.setContent {
            MiAgendaTheme {
                ContactosScreen(
                    contactos = listOf(contactoPrueba),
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

        composeRule.onNodeWithText("Ana García").assertIsDisplayed()
    }

    @Test
    fun listaVacia_muestraMensaje() {
        composeRule.setContent {
            MiAgendaTheme {
                ContactosScreen(
                    contactos = emptyList(),
                    cargando = false,
                    errorMsg = null,
                    textoBusqueda = "",
                    soloFavoritos = false,
                    ultimoContacto = "",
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

        composeRule.onNodeWithText("No hay contactos para mostrar").assertIsDisplayed()
    }

    @Test
    fun clicEnContacto_invocaCallback() {
        var recibido: Contacto? = null

        composeRule.setContent {
            MiAgendaTheme {
                ContactosScreen(
                    contactos = listOf(contactoPrueba),
                    cargando = false,
                    errorMsg = null,
                    textoBusqueda = "",
                    soloFavoritos = false,
                    ultimoContacto = "",
                    onTextoBusquedaChange = {},
                    onSoloFavoritosChange = {},
                    onContactoClick = { recibido = it },
                    onContactoDoubleClick = {},
                    onContactoLongClick = {},
                    onEmailClick = {},
                    onAddClick = {},
                    onAjustesClick = {}
                )
            }
        }

        composeRule.onNodeWithText("Ana García").performClick()
        assertEquals(contactoPrueba, recibido)
    }
}
