package com.example.tickets_colegiomarcelapaz.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.tickets_colegiomarcelapaz.viewmodel.RecuperarViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RecuperarScreen(
    onBack: () -> Unit,
    onRestablecida: () -> Unit,
    viewModel: RecuperarViewModel = viewModel(factory = RecuperarViewModel.Factory),
) {
    val form by viewModel.form.collectAsStateWithLifecycle()
    val state by viewModel.state.collectAsStateWithLifecycle()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Recuperar contraseña") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                    navigationIconContentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                ),
            )
        },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .imePadding()
                .padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(
                text = "¿Olvidaste tu contraseña?",
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.primary,
            )
            Text(
                text = "Ingresa tu correo y te daremos un código de 6 dígitos para crear una nueva.",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(bottom = 16.dp),
            )

            BannerError(state.error)

            CampoTexto(
                value = form.email,
                onValueChange = viewModel::onEmail,
                label = "Correo electrónico",
                error = form.emailError,
                leadingIcon = Icons.Filled.Email,
                keyboardType = KeyboardType.Email,
            )

            AnimatedVisibility(visible = !state.codigoEnviado) {
                BotonPrincipal(texto = "Enviar código", cargando = state.cargando, onClick = viewModel::solicitarCodigo)
            }

            AnimatedVisibility(visible = state.codigoEnviado) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    state.codigoDemo?.let { codigo ->
                        Surface(
                            color = MaterialTheme.colorScheme.secondaryContainer,
                            shape = MaterialTheme.shapes.medium,
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Text(
                                text = "Modo demostración: tu código es $codigo (vence en 10 minutos)",
                                color = MaterialTheme.colorScheme.onSecondaryContainer,
                                style = MaterialTheme.typography.bodyMedium,
                                modifier = Modifier.padding(12.dp),
                            )
                        }
                    }
                    CampoTexto(
                        value = form.codigo,
                        onValueChange = viewModel::onCodigo,
                        label = "Código de 6 dígitos",
                        error = form.codigoError,
                        leadingIcon = Icons.Filled.Refresh,
                        keyboardType = KeyboardType.NumberPassword,
                    )
                    CampoTexto(
                        value = form.password,
                        onValueChange = viewModel::onPassword,
                        label = "Nueva contraseña",
                        error = form.passwordError,
                        leadingIcon = Icons.Filled.Lock,
                        isPassword = true,
                    )
                    CampoTexto(
                        value = form.confirmar,
                        onValueChange = viewModel::onConfirmar,
                        label = "Confirmar nueva contraseña",
                        error = form.confirmarError,
                        leadingIcon = Icons.Filled.Lock,
                        isPassword = true,
                        imeAction = ImeAction.Done,
                    )
                    BotonPrincipal(
                        texto = "Cambiar contraseña",
                        cargando = state.cargando,
                        onClick = { viewModel.restablecer(onRestablecida) },
                    )
                }
            }
        }
    }
}
