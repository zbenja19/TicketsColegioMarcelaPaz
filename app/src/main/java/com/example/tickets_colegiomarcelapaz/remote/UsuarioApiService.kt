package com.example.tickets_colegiomarcelapaz.remote

import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

data class UsuarioDto(
    val id: Long,
    val nombre: String,
    val email: String,
    val rol: String? = null,
)

data class RegistroRequest(
    val nombre: String,
    val email: String,
    val password: String,
    val rol: String = "DOCENTE",
)

data class ActualizarPerfilRequest(
    val nombre: String,
    val email: String,
)

data class RecuperarRequest(
    val email: String,
)

data class RecuperarDto(
    val mensaje: String,
    val codigo: String,
)

data class RestablecerRequest(
    val email: String,
    val codigo: String,
    val password: String,
)

data class LoginRequest(
    val email: String,
    val password: String,
)

interface UsuarioApiService {

    @POST("api/usuarios/registro")
    suspend fun registrar(@Body request: RegistroRequest): UsuarioDto

    @POST("api/usuarios/login")
    suspend fun login(@Body request: LoginRequest): UsuarioDto

    @POST("api/usuarios/recuperar")
    suspend fun recuperar(@Body request: RecuperarRequest): RecuperarDto

    @POST("api/usuarios/restablecer")
    suspend fun restablecer(@Body request: RestablecerRequest): UsuarioDto

    @GET("api/usuarios/{id}")
    suspend fun buscar(@Path("id") id: Long): UsuarioDto

    @PUT("api/usuarios/{id}")
    suspend fun actualizarPerfil(@Path("id") id: Long, @Body request: ActualizarPerfilRequest): UsuarioDto
}
