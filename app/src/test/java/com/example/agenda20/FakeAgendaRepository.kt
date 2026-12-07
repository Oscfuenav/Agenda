package com.example.agenda20

import com.example.agenda20.contacto.Contacto
import com.example.agenda20.db.AgendaRepository
import java.util.UUID

class FakeAgendaRepository : AgendaRepository {

    private val contactos = mutableListOf<Contacto>()

    override fun obtenerTodos(onOk: (List<Contacto>) -> Unit, onError: (String) -> Unit) {
        onOk(contactos.toList())
    }

    override fun buscar(texto: String, onOk: (List<Contacto>) -> Unit, onError: (String) -> Unit) {
        val filtrados = contactos.filter { it.nombre.lowercase().contains(texto.lowercase().trim()) }
        onOk(filtrados)
    }

    override fun obtenerPorId(id: String, onOk: (Contacto?) -> Unit, onError: (String) -> Unit) {
        val contacto = contactos.find { it.id == id }
        onOk(contacto)
    }

    override fun guardar(contacto: Contacto, onOk: () -> Unit, onError: (String) -> Unit) {
        if (contacto.id.isBlank()) {
            val nuevoId = UUID.randomUUID().toString()
            contactos.add(contacto.copy(id = nuevoId))
        } else {
            val index = contactos.indexOfFirst { it.id == contacto.id }
            if (index != -1) {
                contactos[index] = contacto
            } else {
                contactos.add(contacto)
            }
        }
        onOk()
    }

    override fun eliminar(id: String, onOk: () -> Unit, onError: (String) -> Unit) {
        val eliminado = contactos.removeAll { it.id == id }
        if (eliminado) {
            onOk()
        } else {
            onError("Contacto no encontrado")
        }
    }

    fun cantidadContactos(): Int = contactos.size
}
