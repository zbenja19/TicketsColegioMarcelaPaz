package com.example.tickets_colegiomarcelapaz.data

sealed class Rol(val codigo: String, val etiqueta: String) {

    abstract val veTodosLosTickets: Boolean

    abstract fun puedeCrearTickets(): Boolean

    abstract fun puedeAvanzarEstado(): Boolean

    abstract fun puedeEliminar(ticket: Ticket, usuarioId: Long): Boolean

    open fun descripcion(): String = "Usuario del colegio"

    object Docente : Rol("DOCENTE", "Docente") {
        override val veTodosLosTickets = false
        override fun puedeCrearTickets() = true
        override fun puedeAvanzarEstado() = false
        override fun puedeEliminar(ticket: Ticket, usuarioId: Long) = ticket.usuarioId == usuarioId
        override fun descripcion() = "Reporta problemas de su sala"
    }

    object Auxiliar : Rol("AUXILIAR", "Auxiliar de aseo y mantención") {
        override val veTodosLosTickets = true
        override fun puedeCrearTickets() = false
        override fun puedeAvanzarEstado() = true
        override fun puedeEliminar(ticket: Ticket, usuarioId: Long) = false
        override fun descripcion() = "Atiende los reportes y actualiza su estado"
    }

    object Inspector : Rol("INSPECTOR", "Inspector/a") {
        override val veTodosLosTickets = true
        override fun puedeCrearTickets() = true
        override fun puedeAvanzarEstado() = false
        override fun puedeEliminar(ticket: Ticket, usuarioId: Long) = false
        override fun descripcion() = "Supervisa todos los reportes del colegio"
    }

    object Administrador : Rol("ADMINISTRADOR", "Administrador/a") {
        override val veTodosLosTickets = true
        override fun puedeCrearTickets() = true
        override fun puedeAvanzarEstado() = true
        override fun puedeEliminar(ticket: Ticket, usuarioId: Long) = true
        override fun descripcion() = "Gestiona todos los reportes"
    }

    companion object {
        val TODOS: List<Rol> get() = listOf(Docente, Auxiliar, Inspector, Administrador)

        fun desde(codigo: String?): Rol = TODOS.firstOrNull { it.codigo == codigo } ?: Docente
    }
}
