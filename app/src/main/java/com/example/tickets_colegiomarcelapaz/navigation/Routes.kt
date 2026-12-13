package com.example.tickets_colegiomarcelapaz.navigation

object Routes {
    const val WELCOME = "welcome"
    const val LOGIN = "login"
    const val REGISTER = "register"
    const val RECUPERAR = "recuperar"
    const val MAIN = "main"
    const val NUEVO_TICKET = "nuevo_ticket"
    const val PDF = "pdf/{id}"
    fun pdf(id: Long) = "pdf/$id"

    const val HOME = "home"
    const val DOCUMENTOS = "documentos"
    const val PERFIL = "perfil"
}
