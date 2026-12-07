package com.example.agenda20

import com.example.agenda20.contacto.Contacto
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class ContactoRepositoryTest {

    private lateinit var fakeRepository: FakeAgendaRepository

    @Before
    fun setUp() {
        fakeRepository = FakeAgendaRepository()
    }

    @Test
    fun crearContacto_insertaCorrectamente() {
        // 1. Preparación del contacto nuevo (id vacío)
        val nuevoContacto = Contacto(
            id = "",
            nombre = "Carlos López",
            telefono = "655443322",
            email = "carlos@ejemplo.com",
            categoria = "Amigos",
            favorito = true
        )

        // 2. Operación de guardado/creación
        var guardadoExitoso = false
        fakeRepository.guardar(
            contacto = nuevoContacto,
            onOk = { guardadoExitoso = true },
            onError = { }
        )

        // 3. Verificación
        assertTrue(guardadoExitoso)
        assertEquals(1, fakeRepository.cantidadContactos())

        var listaObtenida: List<Contacto> = emptyList()
        fakeRepository.obtenerTodos(
            onOk = { listaObtenida = it },
            onError = { }
        )

        assertEquals(1, listaObtenida.size)
        assertEquals("Carlos López", listaObtenida[0].nombre)
        assertEquals("655443322", listaObtenida[0].telefono)
        assertTrue(listaObtenida[0].id.isNotBlank())
    }

    @Test
    fun eliminarContacto_borraCorrectamente() {
        // 1. Inserción de un contacto previo
        val contactoExistente = Contacto(
            id = "c-100",
            nombre = "Beatriz Martín",
            telefono = "699887766",
            email = "beatriz@ejemplo.com"
        )
        fakeRepository.guardar(
            contacto = contactoExistente,
            onOk = { },
            onError = { }
        )

        assertEquals(1, fakeRepository.cantidadContactos())

        // 2. Operación de borrado
        var eliminadoExitoso = false
        fakeRepository.eliminar(
            id = "c-100",
            onOk = { eliminadoExitoso = true },
            onError = { }
        )

        // 3. Verificación de borrado
        assertTrue(eliminadoExitoso)
        assertEquals(0, fakeRepository.cantidadContactos())

        var contactoRecuperado: Contacto? = null
        fakeRepository.obtenerPorId(
            id = "c-100",
            onOk = { contactoRecuperado = it },
            onError = { }
        )
        assertNull(contactoRecuperado)
    }

    @Test
    fun modeloContacto_propiedadesCorrectas() {
        val contacto = Contacto(
            id = "1",
            nombre = "Juan Pérez",
            telefono = "612345678",
            email = "juan@ejemplo.com",
            categoria = "Trabajo",
            favorito = true,
            notas = "Nota de prueba"
        )

        assertEquals("1", contacto.id)
        assertEquals("Juan Pérez", contacto.nombre)
        assertEquals("612345678", contacto.telefono)
        assertEquals("juan@ejemplo.com", contacto.email)
        assertEquals("Trabajo", contacto.categoria)
        assertTrue(contacto.favorito)
        assertEquals("Nota de prueba", contacto.notas)
    }

    @Test
    fun esTelefonoValido_validaCorrectamente() {
        assertTrue(ContactoFormActivity.esTelefonoValido("612345678"))
        assertFalse(ContactoFormActivity.esTelefonoValido("12345")) // Menos de 9
        assertFalse(ContactoFormActivity.esTelefonoValido("6123456789")) // Más de 9
        assertFalse(ContactoFormActivity.esTelefonoValido("61234567a")) // Letras
    }
}
