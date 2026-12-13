package com.example.tickets_colegiomarcelapaz

import com.example.tickets_colegiomarcelapaz.data.Rol
import com.example.tickets_colegiomarcelapaz.data.Ticket
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class RolTest {

    private val ticketDe5 = Ticket(
        id = 1,
        usuarioId = 5,
        titulo = "Enchufe roto",
        descripcion = "No funciona el enchufe",
        sector = "Sala 12",
        urgencia = "Alta",
        fecha = 0,
    )

    @Test
    fun `desde convierte el codigo del backend en el rol correcto`() {
        assertEquals(Rol.Auxiliar, Rol.desde("AUXILIAR"))
        assertEquals(Rol.Administrador, Rol.desde("ADMINISTRADOR"))
    }

    @Test
    fun `un codigo desconocido o nulo se trata como docente`() {
        assertEquals(Rol.Docente, Rol.desde("OTRO"))
        assertEquals(Rol.Docente, Rol.desde(null))
    }

    @Test
    fun `existen cuatro roles distintos`() {
        assertEquals(4, Rol.TODOS.map { it.codigo }.toSet().size)
    }

    @Test
    fun `docente solo elimina sus propios tickets`() {
        assertTrue(Rol.Docente.puedeEliminar(ticketDe5, usuarioId = 5))
        assertFalse(Rol.Docente.puedeEliminar(ticketDe5, usuarioId = 9))
    }

    @Test
    fun `auxiliar avanza estados pero no crea ni elimina`() {
        assertTrue(Rol.Auxiliar.puedeAvanzarEstado())
        assertFalse(Rol.Auxiliar.puedeCrearTickets())
        assertFalse(Rol.Auxiliar.puedeEliminar(ticketDe5, usuarioId = 5))
    }

    @Test
    fun `administrador puede hacer todo`() {
        val rol: Rol = Rol.Administrador
        assertTrue(rol.puedeCrearTickets())
        assertTrue(rol.puedeAvanzarEstado())
        assertTrue(rol.puedeEliminar(ticketDe5, usuarioId = 99))
        assertTrue(rol.veTodosLosTickets)
    }

    @Test
    fun `solo el docente no ve todos los tickets`() {
        assertEquals(listOf(Rol.Docente), Rol.TODOS.filter { !it.veTodosLosTickets })
    }
}
