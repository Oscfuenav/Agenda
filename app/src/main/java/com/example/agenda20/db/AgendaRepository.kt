package com.example.agenda20.db

import com.example.agenda20.contacto.Contacto

// Una interfaz para definir que quiero hacer
interface AgendaRepository {
    fun obtenerTodos(onOk: (List<Contacto>) -> Unit, onError: (String) -> Unit)
    fun buscar(texto: String, onOk: (List<Contacto>) -> Unit, onError: (String) -> Unit)
    fun obtenerPorId(id: String, onOk: (Contacto?) -> Unit, onError: (String) -> Unit)
    fun guardar(contacto: Contacto, onOk: () -> Unit, onError: (String) -> Unit)
    fun eliminar(id: String, onOk: () -> Unit, onError: (String) -> Unit)
}
