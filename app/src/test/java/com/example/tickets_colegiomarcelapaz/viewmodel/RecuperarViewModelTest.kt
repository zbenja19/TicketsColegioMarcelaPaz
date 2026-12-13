package com.example.tickets_colegiomarcelapaz.viewmodel

import com.example.tickets_colegiomarcelapaz.MainDispatcherRule
import com.example.tickets_colegiomarcelapaz.repository.UsuarioRepository
import com.example.tickets_colegiomarcelapaz.validation.validateCodigo
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import java.io.IOException
import kotlinx.coroutines.test.runTest
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import retrofit2.HttpException
import retrofit2.Response

class RecuperarViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val repository = mockk<UsuarioRepository>(relaxUnitFun = true)
    private val viewModel = RecuperarViewModel(repository)

    private fun httpError(codigo: Int) = HttpException(Response.error<Unit>(codigo, "".toResponseBody()))

    private fun llenarClave() {
        viewModel.onCodigo("123456")
        viewModel.onPassword("nueva1234")
        viewModel.onConfirmar("nueva1234")
    }

    @Test
    fun `validateCodigo exige exactamente 6 digitos`() {
        assertEquals("Ingresa el código", validateCodigo(""))
        assertEquals("El código tiene 6 dígitos", validateCodigo("12a4"))
        assertNull(validateCodigo("123456"))
    }

    @Test
    fun `el campo codigo solo acepta numeros y maximo 6`() {
        viewModel.onCodigo("12ab345678")

        assertEquals("123456", viewModel.form.value.codigo)
    }

    @Test
    fun `correo invalido no pide codigo al servidor`() = runTest {
        viewModel.onEmail("correo-malo")

        viewModel.solicitarCodigo()

        assertTrue(viewModel.form.value.emailError != null)
        coVerify(exactly = 0) { repository.solicitarCodigo(any()) }
    }

    @Test
    fun `solicitar codigo pasa al segundo paso`() = runTest {
        coEvery { repository.solicitarCodigo("mazi@colegio.cl") } returns "123456"
        viewModel.onEmail("mazi@colegio.cl")

        viewModel.solicitarCodigo()

        assertTrue(viewModel.state.value.codigoEnviado)
        assertEquals("123456", viewModel.state.value.codigoDemo)
    }

    @Test
    fun `correo no registrado muestra mensaje`() = runTest {
        coEvery { repository.solicitarCodigo(any()) } throws httpError(404)
        viewModel.onEmail("nadie@colegio.cl")

        viewModel.solicitarCodigo()

        assertEquals("No existe una cuenta con ese correo", viewModel.state.value.error)
    }

    @Test
    fun `codigo vencido muestra mensaje`() = runTest {
        coEvery { repository.restablecer(any(), any(), any()) } throws httpError(400)
        viewModel.onEmail("mazi@colegio.cl")
        llenarClave()

        viewModel.restablecer {}

        assertEquals("Código inválido o vencido", viewModel.state.value.error)
    }

    @Test
    fun `restablecer correcto llama al servidor y avisa`() = runTest {
        viewModel.onEmail("mazi@colegio.cl")
        llenarClave()
        var listo = false

        viewModel.restablecer { listo = true }

        assertTrue(listo)
        coVerify { repository.restablecer("mazi@colegio.cl", "123456", "nueva1234") }
    }

    @Test
    fun `sin conexion al restablecer muestra mensaje`() = runTest {
        coEvery { repository.restablecer(any(), any(), any()) } throws IOException("sin red")
        viewModel.onEmail("mazi@colegio.cl")
        llenarClave()

        viewModel.restablecer {}

        assertEquals(AuthViewModel.SIN_CONEXION, viewModel.state.value.error)
    }
}
