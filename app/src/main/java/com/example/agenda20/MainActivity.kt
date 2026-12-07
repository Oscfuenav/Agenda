package com.example.agenda20

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.appcompat.app.AlertDialog
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import com.example.agenda20.contacto.Contacto
import com.example.agenda20.db.RepositoryProvider
import com.example.agenda20.ui.compose.ContactosScreen
import com.example.agenda20.ui.theme.MiAgendaTheme

class MainActivity : ComponentActivity() {

    private companion object {
        private const val TAG = "MainActivity"
        private const val PREFS_NAME = "MiAgendaPrefs"
        private const val KEY_ULTIMO_CONTACTO = "KEY_ULTIMO_CONTACTO"
        private const val KEY_SOLO_FAVORITOS = "KEY_SOLO_FAVORITOS"
        private const val KEY_TEXTO_BUSQUEDA = "KEY_TEXTO_BUSQUEDA"
    }

    private val repository by lazy { RepositoryProvider.get(this) }

    private var contactosLista by mutableStateOf<List<Contacto>>(emptyList())
    private var cargando by mutableStateOf(false)
    private var errorMsg by mutableStateOf<String?>(null)

    private var soloFavoritosActivo by mutableStateOf(false)
    private var textoBusquedaActual by mutableStateOf("")
    private var ordenActual by mutableStateOf("nombre")
    private var ultimoContactoNombre by mutableStateOf("Ninguno")

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        Log.d(TAG, "onCreate invocado")

        if (savedInstanceState != null) {
            soloFavoritosActivo = savedInstanceState.getBoolean(KEY_SOLO_FAVORITOS, false)
            textoBusquedaActual = savedInstanceState.getString(KEY_TEXTO_BUSQUEDA, "") ?: ""
        }

        setContent {
            MiAgendaTheme {
                ContactosScreen(
                    contactos = contactosLista,
                    cargando = cargando,
                    errorMsg = errorMsg,
                    textoBusqueda = textoBusquedaActual,
                    soloFavoritos = soloFavoritosActivo,
                    ultimoContacto = ultimoContactoNombre,
                    onTextoBusquedaChange = { nuevoTexto ->
                        textoBusquedaActual = nuevoTexto
                        cargarDatos()
                    },
                    onSoloFavoritosChange = { nuevoValor ->
                        soloFavoritosActivo = nuevoValor
                        cargarDatos()
                    },
                    onContactoClick = { contacto ->
                        abrirDetalleContacto(contacto.id)
                    },
                    onContactoDoubleClick = { contacto ->
                        abrirFormularioEditar(contacto.id)
                    },
                    onContactoLongClick = { contacto ->
                        confirmarYEliminarContacto(contacto)
                    },
                    onEmailClick = { contacto ->
                        contacto.email?.let { email -> abrirEnviarEmail(email) }
                    },
                    onAddClick = {
                        val intent = Intent(this, ContactoFormActivity::class.java)
                        startActivity(intent)
                    },
                    onAjustesClick = {
                        val intent = Intent(this, AjustesActivity::class.java)
                        startActivity(intent)
                    }
                )
            }
        }
    }

    override fun onResume() {
        super.onResume()
        Log.d(TAG, "onResume invocado - Recargando datos")
        cargarOrdenDefectoPrefs()
        cargarUltimoContactoDePrefs()
        cargarDatos()
    }

    private fun cargarOrdenDefectoPrefs() {
        val prefs = getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        ordenActual = prefs.getString(AjustesActivity.KEY_ORDEN_DEFECTO, "nombre") ?: "nombre"
    }

    private fun cargarUltimoContactoDePrefs() {
        val prefs = getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        ultimoContactoNombre = prefs.getString(KEY_ULTIMO_CONTACTO, null) ?: "Ninguno"
    }

    private fun cargarDatos() {
        cargando = true
        errorMsg = null

        val onRespuestaOk: (List<Contacto>) -> Unit = { listaCompleta ->
            cargando = false
            errorMsg = null

            var listaProcesada = if (soloFavoritosActivo) {
                listaCompleta.filter { it.favorito }
            } else {
                listaCompleta
            }

            listaProcesada = if (ordenActual == "categoria") {
                listaProcesada.sortedWith(compareBy({ it.categoria.lowercase() }, { it.nombre.lowercase() }))
            } else {
                listaProcesada.sortedBy { it.nombre.lowercase() }
            }

            contactosLista = listaProcesada
        }

        val onRespuestaError: (String) -> Unit = { msg ->
            cargando = false
            errorMsg = msg
        }

        if (textoBusquedaActual.isBlank()) {
            repository.obtenerTodos(onOk = onRespuestaOk, onError = onRespuestaError)
        } else {
            repository.buscar(texto = textoBusquedaActual, onOk = onRespuestaOk, onError = onRespuestaError)
        }
    }

    private fun abrirDetalleContacto(id: String) {
        val intent = Intent(this, ContactoDetalleActivity::class.java).apply {
            putExtra(ContactoDetalleActivity.EXTRA_CONTACTO_ID, id)
        }
        startActivity(intent)
    }

    private fun abrirFormularioEditar(id: String) {
        val intent = Intent(this, ContactoFormActivity::class.java).apply {
            putExtra(ContactoFormActivity.EXTRA_CONTACTO_ID, id)
        }
        startActivity(intent)
    }

    private fun confirmarYEliminarContacto(contacto: Contacto) {
        val prefs = getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val pedirConfirmacion = prefs.getBoolean(AjustesActivity.KEY_CONFIRMAR_BORRADO, true)

        if (pedirConfirmacion) {
            AlertDialog.Builder(this)
                .setTitle(R.string.dialog_eliminar_titulo)
                .setMessage(getString(R.string.dialog_eliminar_mensaje, contacto.nombre))
                .setPositiveButton(R.string.dialog_eliminar_confirmar) { _, _ ->
                    ejecutarEliminacion(contacto.id)
                }
                .setNegativeButton(R.string.dialog_cancelar, null)
                .show()
        } else {
            ejecutarEliminacion(contacto.id)
        }
    }

    private fun ejecutarEliminacion(id: String) {
        repository.eliminar(
            id = id,
            onOk = {
                Toast.makeText(this, R.string.contacto_eliminado, Toast.LENGTH_SHORT).show()
                cargarDatos()
            },
            onError = { error ->
                Toast.makeText(this, error, Toast.LENGTH_SHORT).show()
            }
        )
    }

    private fun abrirEnviarEmail(email: String) {
        val intent = Intent(Intent.ACTION_SENDTO).apply {
            data = Uri.parse("mailto:$email")
        }
        try {
            startActivity(intent)
        } catch (e: Exception) {
            Toast.makeText(this, R.string.error_abrir_email, Toast.LENGTH_SHORT).show()
        }
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putBoolean(KEY_SOLO_FAVORITOS, soloFavoritosActivo)
        outState.putString(KEY_TEXTO_BUSQUEDA, textoBusquedaActual)
        Log.d(TAG, "onSaveInstanceState invocado")
    }

    override fun onStart() {
        super.onStart()
        Log.d(TAG, "onStart invocado")
    }

    override fun onPause() {
        super.onPause()
        Log.d(TAG, "onPause invocado")
    }

    override fun onStop() {
        super.onStop()
        Log.d(TAG, "onStop invocado")
    }

    override fun onDestroy() {
        super.onDestroy()
        Log.d(TAG, "onDestroy invocado")
    }
}
