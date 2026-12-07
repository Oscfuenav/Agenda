package com.example.agenda20

import android.content.Context
import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.example.agenda20.contacto.Contacto
import com.example.agenda20.db.RepositoryProvider
import com.example.agenda20.ui.compose.ContactoFormScreen
import com.example.agenda20.ui.theme.MiAgendaTheme

class ContactoFormActivity : ComponentActivity() {

    companion object {
        private const val TAG = "ContactoFormActivity"
        const val EXTRA_CONTACTO_ID = "EXTRA_CONTACTO_ID"
        private const val PREFS_NAME = "MiAgendaPrefs"
        private const val KEY_ULTIMO_CONTACTO = "KEY_ULTIMO_CONTACTO"

        fun esTelefonoValido(telefono: String): Boolean {
            return telefono.length == 9 && telefono.all { it.isDigit() }
        }
    }

    private val repository by lazy { RepositoryProvider.get(this) }

    private var contactoId: String = ""
    private var contactoExistente by mutableStateOf<Contacto?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        Log.d(TAG, "onCreate invocado")

        contactoId = intent.getStringExtra(EXTRA_CONTACTO_ID) ?: ""

        cargarDatosContactoExistente()

        setContent {
            MiAgendaTheme {
                ContactoFormScreen(
                    contactoInicial = contactoExistente,
                    onGuardar = { contactoAGuardar ->
                        guardarContacto(contactoAGuardar)
                    },
                    onCancelar = {
                        finish()
                    }
                )
            }
        }
    }

    private fun cargarDatosContactoExistente() {
        if (contactoId.isNotBlank()) {
            repository.obtenerPorId(
                id = contactoId,
                onOk = { contacto ->
                    if (contacto != null) {
                        contactoExistente = contacto
                    }
                },
                onError = { error ->
                    Toast.makeText(this, error, Toast.LENGTH_SHORT).show()
                }
            )
        }
    }

    private fun guardarContacto(contactoAGuardar: Contacto) {
        val esNuevoContacto = contactoExistente == null

        repository.guardar(
            contacto = contactoAGuardar,
            onOk = {
                if (esNuevoContacto) {
                    val prefs = getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                    prefs.edit().putString(KEY_ULTIMO_CONTACTO, contactoAGuardar.nombre).apply()
                }
                Toast.makeText(this, R.string.contacto_guardado, Toast.LENGTH_SHORT).show()
                finish()
            },
            onError = { error ->
                Toast.makeText(this, error, Toast.LENGTH_SHORT).show()
            }
        )
    }

    override fun onStart() {
        super.onStart()
        Log.d(TAG, "onStart invocado")
    }

    override fun onResume() {
        super.onResume()
        Log.d(TAG, "onResume invocado")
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
