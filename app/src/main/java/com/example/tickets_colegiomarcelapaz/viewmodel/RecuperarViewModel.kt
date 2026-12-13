package com.example.tickets_colegiomarcelapaz.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.tickets_colegiomarcelapaz.TicketsApp
import com.example.tickets_colegiomarcelapaz.repository.UsuarioRepository
import com.example.tickets_colegiomarcelapaz.validation.validateCodigo
import com.example.tickets_colegiomarcelapaz.validation.validateConfirmPassword
import com.example.tickets_colegiomarcelapaz.validation.validateEmail
import com.example.tickets_colegiomarcelapaz.validation.validatePassword
import java.io.IOException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import retrofit2.HttpException

data class RecuperarForm(
    val email: String = "",
    val codigo: String = "",
    val password: String = "",
    val confirmar: String = "",
    val intentadoEmail: Boolean = false,
    val intentadoClave: Boolean = false,
) {
    val emailError get() = if (intentadoEmail) validateEmail(email) else null
    val codigoError get() = if (intentadoClave) validateCodigo(codigo) else null
    val passwordError get() = if (intentadoClave) validatePassword(password, strict = true) else null
    val confirmarError get() = if (intentadoClave) validateConfirmPassword(password, confirmar) else null
    val claveValida
        get() = validateCodigo(codigo) == null &&
                validatePassword(password, strict = true) == null &&
                validateConfirmPassword(password, confirmar) == null
}

data class RecuperarUiState(
    val cargando: Boolean = false,
    val error: String? = null,
    val codigoEnviado: Boolean = false,
    val codigoDemo: String? = null,
)

class RecuperarViewModel(private val repository: UsuarioRepository) : ViewModel() {

    private val _form = MutableStateFlow(RecuperarForm())
    val form: StateFlow<RecuperarForm> = _form.asStateFlow()

    private val _state = MutableStateFlow(RecuperarUiState())
    val state: StateFlow<RecuperarUiState> = _state.asStateFlow()

    fun onEmail(v: String) = _form.update { it.copy(email = v) }
    fun onCodigo(v: String) = _form.update { it.copy(codigo = v.filter(Char::isDigit).take(6)) }
    fun onPassword(v: String) = _form.update { it.copy(password = v) }
    fun onConfirmar(v: String) = _form.update { it.copy(confirmar = v) }

    fun solicitarCodigo() {
        _form.update { it.copy(intentadoEmail = true) }
        val form = _form.value
        if (validateEmail(form.email) != null || _state.value.cargando) return
        viewModelScope.launch {
            _state.update { it.copy(cargando = true, error = null) }
            try {
                val codigo = repository.solicitarCodigo(form.email)
                _state.update { it.copy(cargando = false, codigoEnviado = true, codigoDemo = codigo) }
            } catch (e: IOException) {
                mostrarError(AuthViewModel.SIN_CONEXION)
            } catch (e: HttpException) {
                mostrarError(if (e.code() == 404) "No existe una cuenta con ese correo" else "Error del servidor (${e.code()})")
            }
        }
    }

    fun restablecer(onSuccess: () -> Unit) {
        _form.update { it.copy(intentadoClave = true) }
        val form = _form.value
        if (!form.claveValida || _state.value.cargando) return
        viewModelScope.launch {
            _state.update { it.copy(cargando = true, error = null) }
            try {
                repository.restablecer(form.email, form.codigo, form.password)
                _state.value = RecuperarUiState()
                _form.value = RecuperarForm()
                onSuccess()
            } catch (e: IOException) {
                mostrarError(AuthViewModel.SIN_CONEXION)
            } catch (e: HttpException) {
                mostrarError(if (e.code() == 400) "Código inválido o vencido" else "Error del servidor (${e.code()})")
            }
        }
    }

    private fun mostrarError(mensaje: String) {
        _state.update { it.copy(cargando = false, error = mensaje) }
    }

    companion object {
        val Factory = viewModelFactory {
            initializer {
                val app = this[APPLICATION_KEY] as TicketsApp
                RecuperarViewModel(app.usuarioRepository)
            }
        }
    }
}
