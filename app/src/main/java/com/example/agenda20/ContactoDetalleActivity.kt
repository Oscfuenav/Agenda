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
import androidx.compose.runtime.setValue
import com.example.agenda20.contacto.Contacto
import com.example.agenda20.db.RepositoryProvider
import com.example.agenda20.ui.compose.DetalleContactoScreen
import com.example.agenda20.ui.theme.MiAgendaTheme

class ContactoDetalleActivity : ComponentActivity() {

    companion object {
        private const val TAG = "ContactoDetalleActivity"
        const val EXTRA_CONTACTO_ID = "EXTRA_CONTACTO_ID"
    }

    private val repository by lazy { RepositoryProvider.get(this) }

    private var contactoId: String = ""
    private var contactoActual by mutableStateOf<Contacto?>(null)
    private var cargando by mutableStateOf(false)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        Log.d(TAG, "onCreate invocado")

        contactoId = intent.getStringExtra(EXTRA_CONTACTO_ID) ?: ""

        setContent {
            MiAgendaTheme {
                DetalleContactoScreen(
                    contacto = contactoActual,
                    cargando = cargando,
                    onVolver = { finish() },
                    onLlamar = { telefono -> abrirMarcadorTelefonico(telefono) },
                    onCorreo = { email -> abrirEnviarEmail(email) },
                    onEditar = { c ->
                        val intent = Intent(this, ContactoFormActivity::class.java).apply {
                            putExtra(ContactoFormActivity.EXTRA_CONTACTO_ID, c.id)
                        }
                        startActivity(intent)
                    },
                    onEliminar = { c ->
                        mostrarDialogoEliminar(c)
                    }
                )
            }
        }
    }

    override fun onResume() {
        super.onResume()
        Log.d(TAG, "onResume invocado")
        cargarContacto()
    }

    private fun cargarContacto() {
        if (contactoId.isBlank()) {
            Toast.makeText(this, "ID de contacto no válido", Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        cargando = true
        repository.obtenerPorId(
            id = contactoId,
            onOk = { contacto ->
                cargando = false
                if (contacto != null) {
                    contactoActual = contacto
                } else {
                    Toast.makeText(this, "Contacto no encontrado", Toast.LENGTH_SHORT).show()
                    finish()
                }
            },
            onError = { error ->
                cargando = false
                Toast.makeText(this, error, Toast.LENGTH_SHORT).show()
            }
        )
    }

    private fun abrirMarcadorTelefonico(telefono: String) {
        val intent = Intent(Intent.ACTION_DIAL).apply {
            data = Uri.parse("tel:$telefono")
        }
        try {
            startActivity(intent)
        } catch (e: Exception) {
            Toast.makeText(this, R.string.error_abrir_marcador, Toast.LENGTH_SHORT).show()
        }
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

    private fun mostrarDialogoEliminar(contacto: Contacto) {
        val prefs = getSharedPreferences(AjustesActivity.PREFS_NAME, Context.MODE_PRIVATE)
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
