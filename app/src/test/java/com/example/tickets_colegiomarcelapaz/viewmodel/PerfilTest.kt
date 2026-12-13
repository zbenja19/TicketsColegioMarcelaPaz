package com.example.tickets_colegiomarcelapaz.viewmodel

import com.example.tickets_colegiomarcelapaz.MainDispatcherRule
import com.example.tickets_colegiomarcelapaz.data.SessionManager
import com.example.tickets_colegiomarcelapaz.data.Usuario
import com.example.tickets_colegiomarcelapaz.repository.UsuarioRepository
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import java.io.IOException
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import retrofit2.HttpException
import retrofit2.Response

class PerfilTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val repository = mockk<UsuarioRepository>()
    private val session = mockk<SessionManager>(relaxUnitFun = true)

    private val usuario = Usuario(id = 7, nombre = "Mazi", email = "mazi@colegio.cl")

    private fun crearViewModel(): AuthViewModel {
        every { session.usuarioId } returns flowOf(7L)
        coEvery { repository.obtenerPorId(7) } returns usuario
        return AuthViewModel(repository, session).apply { iniciarEdicionPerfil() }
    }

    @Test
    fun `iniciar edicion carga los datos actuales en el formulario`() = runTest {
        val viewModel = crearViewModel()

        assertEquals("Mazi", viewModel.perfilForm.value.nombre)
        assertEquals("mazi@colegio.cl", viewModel.perfilForm.value.email)
    }

    @Test
    fun `datos invalidos no llaman al servidor`() = runTest {
        val viewModel = crearViewModel()
        viewModel.onPerfilNombre("ab")

        viewModel.guardarPerfil {}

        assertTrue(viewModel.perfilForm.value.nombreError != null)
        coVerify(exactly = 0) { repository.actualizarPerfil(any(), any(), any()) }
    }

    @Test
    fun `guardar perfil actualiza el usuario de la sesion`() = runTest {
        val editado = usuario.copy(nombre = "Mazi Rojas")
        coEvery { repository.actualizarPerfil(7, "Mazi Rojas", "mazi@colegio.cl") } returns editado
        val viewModel = crearViewModel()
        viewModel.onPerfilNombre("Mazi Rojas")
        var listo = false

        viewModel.guardarPerfil { listo = true }

        assertTrue(listo)
        assertEquals("Mazi Rojas", viewModel.state.value.usuario?.nombre)
        assertFalse(viewModel.state.value.cargando)
    }

    @Test
    fun `correo en uso muestra mensaje claro`() = runTest {
        coEvery { repository.actualizarPerfil(any(), any(), any()) } throws
            HttpException(Response.error<Unit>(409, "".toResponseBody()))
        val viewModel = crearViewModel()

        viewModel.guardarPerfil {}

        assertEquals("Ese correo ya está en uso", viewModel.state.value.error)
    }

    @Test
    fun `sin conexion muestra el mensaje de servidor apagado`() = runTest {
        coEvery { repository.actualizarPerfil(any(), any(), any()) } throws IOException("sin red")
        val viewModel = crearViewModel()

        viewModel.guardarPerfil {}

        assertEquals(AuthViewModel.SIN_CONEXION, viewModel.state.value.error)
    }
}
