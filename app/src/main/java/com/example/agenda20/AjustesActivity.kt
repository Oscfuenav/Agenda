package com.example.agenda20

import android.content.Context
import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.example.agenda20.ui.compose.AjustesScreen
import com.example.agenda20.ui.theme.MiAgendaTheme

class AjustesActivity : ComponentActivity() {

    companion object {
        private const val TAG = "AjustesActivity"
        const val PREFS_NAME = "MiAgendaPrefs"
        const val KEY_ORDEN_DEFECTO = "KEY_ORDEN_DEFECTO"
        const val KEY_CONFIRMAR_BORRADO = "KEY_CONFIRMAR_BORRADO"
    }

    private var ordenDefecto by mutableStateOf("nombre")
    private var confirmarBorrado by mutableStateOf(true)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        Log.d(TAG, "onCreate invocado")

        cargarAjustes()

        setContent {
            MiAgendaTheme {
                AjustesScreen(
                    ordenDefecto = ordenDefecto,
                    confirmarBorrado = confirmarBorrado,
                    onOrdenDefectoChange = { nuevoOrden ->
                        ordenDefecto = nuevoOrden
                        guardarAjusteString(KEY_ORDEN_DEFECTO, nuevoOrden)
                    },
                    onConfirmarBorradoChange = { nuevoValor ->
                        confirmarBorrado = nuevoValor
                        guardarAjusteBoolean(KEY_CONFIRMAR_BORRADO, nuevoValor)
                    },
                    onVolver = { finish() }
                )
            }
        }
    }

    private fun cargarAjustes() {
        val prefs = getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        ordenDefecto = prefs.getString(KEY_ORDEN_DEFECTO, "nombre") ?: "nombre"
        confirmarBorrado = prefs.getBoolean(KEY_CONFIRMAR_BORRADO, true)
    }

    private fun guardarAjusteString(key: String, valor: String) {
        val prefs = getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit().putString(key, valor).apply()
    }

    private fun guardarAjusteBoolean(key: String, valor: Boolean) {
        val prefs = getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit().putBoolean(key, valor).apply()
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
