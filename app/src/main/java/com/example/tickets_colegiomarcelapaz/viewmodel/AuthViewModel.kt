package com.example.tickets_colegiomarcelapaz.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.tickets_colegiomarcelapaz.TicketsApp
import com.example.tickets_colegiomarcelapaz.data.Rol
import com.example.tickets_colegiomarcelapaz.data.SessionManager
import com.example.tickets_colegiomarcelapaz.data.Usuario
import com.example.tickets_colegiomarcelapaz.repository.UsuarioRepository
import com.example.tickets_colegiomarcelapaz.validation.validateConfirmPassword
import com.example.tickets_colegiomarcelapaz.validation.validateEmail
import com.example.tickets_colegiomarcelapaz.validation.validateName
import com.example.tickets_colegiomarcelapaz.validation.validatePassword
import java.io.IOException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import retrofit2.HttpException

data class AuthUiState(
    val cargando: Boolean = false,
    val error: String? = null,
    val usuario: Usuario? = null,
    val sesionVerificada: Boolean = false,
)

data class LoginForm(
    val email: String = "",
    val password: String = "",
    val intentado: Boolean = false,
) {
    val emailError get() = if (intentado) validateEmail(email) else null
    val passwordError get() = if (intentado) validatePassword(password, strict = false) else null
    val esValido get() = validateEmail(email) == null && validatePassword(password, strict = false) == null
}

data class RegisterForm(
    val nombre: String = "",
    val email: String = "",
    val password: String = "",
    val confirmar: String = "",
    val rol: Rol = Rol.Docente,
    val intentado: Boolean = false,
) {
    val nombreError get() = if (intentado) validateName(nombre) else null
    val emailError get() = if (intentado) validateEmail(email) else null
    val passwordError get() = if (intentado) validatePassword(password, strict = true) else null
    val confirmarError get() = if (intentado) validateConfirmPassword(password, confirmar) else null
    val esValido
        get() = validateName(nombre) == null &&
                validateEmail(email) == null &&
                validatePassword(password, strict = true) == null &&
                validateConfirmPassword(password, confirmar) == null
}

data class PerfilForm(
    val nombre: String = "",
    val email: String = "",
    val intentado: Boolean = false,
) {
    val nombreError get() = if (intentado) validateName(nombre) else null
    val emailError get() = if (intentado) validateEmail(email) else null
    val esValido get() = validateName(nombre) == null && validateEmail(email) == null
}

class AuthViewModel(
    private val repository: UsuarioRepository,
    private val session: SessionManager,
) : ViewModel() {

    private val _state = MutableStateFlow(AuthUiState())
    val state: StateFlow<AuthUiState> = _state.asStateFlow()

    private val _loginForm = MutableStateFlow(LoginForm())
    val loginForm: StateFlow<LoginForm> = _loginForm.asStateFlow()

    private val _registerForm = MutableStateFlow(RegisterForm())
    val registerForm: StateFlow<RegisterForm> = _registerForm.asStateFlow()

    private val _perfilForm = MutableStateFlow(PerfilForm())
    val perfilForm: StateFlow<PerfilForm> = _perfilForm.asStateFlow()

    init {
        restaurarSesion()
    }

    private fun restaurarSesion() {
        viewModelScope.launch {
            val id = session.usuarioId.first()
            val usuario = id?.let { repository.obtenerPorId(it) }
            if (id != null && usuario == null) session.cerrar()
            _state.update { it.copy(usuario = usuario, sesionVerificada = true) }
        }
    }

    fun onLoginEmail(v: String) = _loginForm.update { it.copy(email = v) }
    fun onLoginPassword(v: String) = _loginForm.update { it.copy(password = v) }

    fun onRegisterNombre(v: String) = _registerForm.update { it.copy(nombre = v) }
    fun onRegisterEmail(v: String) = _registerForm.update { it.copy(email = v) }
    fun onRegisterPassword(v: String) = _registerForm.update { it.copy(password = v) }
    fun onRegisterConfirmar(v: String) = _registerForm.update { it.copy(confirmar = v) }
    fun onRegisterRol(v: Rol) = _registerForm.update { it.copy(rol = v) }

    fun onPerfilNombre(v: String) = _perfilForm.update { it.copy(nombre = v) }
    fun onPerfilEmail(v: String) = _perfilForm.update { it.copy(email = v) }

    fun iniciarEdicionPerfil() {
        val usuario = _state.value.usuario ?: return
        _perfilForm.value = PerfilForm(nombre = usuario.nombre, email = usuario.email)
        _state.update { it.copy(error = null) }
    }

    fun guardarPerfil(onSuccess: () -> Unit) {
        _perfilForm.update { it.copy(intentado = true) }
        val form = _perfilForm.value
        val actual = _state.value.usuario ?: return
        if (!form.esValido || _state.value.cargando) return
        viewModelScope.launch {
            _state.update { it.copy(cargando = true, error = null) }
            try {
                val usuario = repository.actualizarPerfil(actual.id, form.nombre, form.email)
                _state.update { it.copy(cargando = false, usuario = usuario) }
                onSuccess()
            } catch (e: IOException) {
                mostrarError(SIN_CONEXION)
            } catch (e: HttpException) {
                mostrarError(
                    when (e.code()) {
                        409 -> "Ese correo ya está en uso"
                        400 -> "Los datos no son válidos"
                        else -> "Error del servidor (${e.code()})"
                    }
                )
            }
        }
    }

    fun login(onSuccess: () -> Unit) {
        _loginForm.update { it.copy(intentado = true) }
        val form = _loginForm.value
        if (!form.esValido || _state.value.cargando) return
        viewModelScope.launch {
            _state.update { it.copy(cargando = true, error = null) }
            try {
                val usuario = repository.login(form.email, form.password)
                iniciarSesion(usuario, onSuccess)
            } catch (e: IOException) {
                mostrarError(SIN_CONEXION)
            } catch (e: HttpException) {
                mostrarError(if (e.code() == 401) "Correo o contraseña incorrectos" else "Error del servidor (${e.code()})")
            }
        }
    }

    fun registrar(onSuccess: () -> Unit) {
        _registerForm.update { it.copy(intentado = true) }
        val form = _registerForm.value
        if (!form.esValido || _state.value.cargando) return
        viewModelScope.launch {
            _state.update { it.copy(cargando = true, error = null) }
            try {
                val usuario = repository.registrar(form.nombre, form.email, form.password, form.rol.codigo)
                iniciarSesion(usuario, onSuccess)
            } catch (e: IOException) {
                mostrarError(SIN_CONEXION)
            } catch (e: HttpException) {
                mostrarError(
                    when (e.code()) {
                        409 -> "Este correo ya está registrado"
                        400 -> "Los datos no son válidos"
                        else -> "Error del servidor (${e.code()})"
                    }
                )
            }
        }
    }

    fun cerrarSesion(onDone: () -> Unit) {
        viewModelScope.launch {
            session.cerrar()
            _state.update { it.copy(usuario = null, error = null) }
            limpiarFormularios()
            onDone()
        }
    }

    fun limpiarError() {
        _state.update { it.copy(error = null) }
    }

    private suspend fun iniciarSesion(usuario: Usuario, onSuccess: () -> Unit) {
        session.guardar(usuario.id)
        _state.update { it.copy(cargando = false, usuario = usuario) }
        limpiarFormularios()
        onSuccess()
    }

    private fun mostrarError(mensaje: String) {
        _state.update { it.copy(cargando = false, error = mensaje) }
    }

    private fun limpiarFormularios() {
        _loginForm.value = LoginForm()
        _registerForm.value = RegisterForm()
    }

    companion object {
        const val SIN_CONEXION = "Sin conexión con el servidor. Revisa que esté encendido."

        val Factory = viewModelFactory {
            initializer {
                val app = this[APPLICATION_KEY] as TicketsApp
                AuthViewModel(app.usuarioRepository, app.sessionManager)
            }
        }
    }
}
