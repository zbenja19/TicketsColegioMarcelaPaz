package com.example.tickets_colegiomarcelapaz.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.tickets_colegiomarcelapaz.viewmodel.PerfilForm

@Composable
fun PerfilScreen(
    nombre: String,
    email: String,
    rol: String,
    form: PerfilForm,
    cargando: Boolean,
    errorMessage: String?,
    onEditar: () -> Unit,
    onNombreChange: (String) -> Unit,
    onEmailChange: (String) -> Unit,
    onGuardar: (onListo: () -> Unit) -> Unit,
    onLogout: () -> Unit,
) {
    var editando by rememberSaveable { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Surface(
            shape = CircleShape,
            color = MaterialTheme.colorScheme.secondary,
            modifier = Modifier
                .padding(top = 24.dp)
                .size(96.dp),
        ) {
            Box(contentAlignment = Alignment.Center) {
                Text(
                    text = nombre.firstOrNull()?.uppercase() ?: "?",
                    color = MaterialTheme.colorScheme.onSecondary,
                    fontSize = 40.sp,
                    fontWeight = FontWeight.Bold,
                )
            }
        }
        Text(nombre, style = MaterialTheme.typography.headlineSmall)
        Text(email, style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(rol, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)

        AnimatedVisibility(visible = !editando) {
            OutlinedButton(
                onClick = {
                    onEditar()
                    editando = true
                },
                modifier = Modifier.fillMaxWidth(),
            ) {
                Icon(Icons.Filled.Edit, contentDescription = null, modifier = Modifier.padding(end = 8.dp))
                Text("Editar perfil")
            }
        }

        AnimatedVisibility(visible = editando) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                BannerError(errorMessage)
                CampoTexto(
                    value = form.nombre,
                    onValueChange = onNombreChange,
                    label = "Nombre completo",
                    error = form.nombreError,
                    leadingIcon = Icons.Filled.Person,
                )
                CampoTexto(
                    value = form.email,
                    onValueChange = onEmailChange,
                    label = "Correo electrónico",
                    error = form.emailError,
                    leadingIcon = Icons.Filled.Email,
                    keyboardType = KeyboardType.Email,
                )
                BotonPrincipal(
                    texto = "Guardar cambios",
                    cargando = cargando,
                    onClick = { onGuardar { editando = false } },
                )
                TextButton(onClick = { editando = false }, modifier = Modifier.fillMaxWidth()) {
                    Text("Cancelar")
                }
            }
        }

        OutlinedButton(
            onClick = onLogout,
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 24.dp),
        ) {
            Icon(Icons.AutoMirrored.Filled.ExitToApp, contentDescription = null, modifier = Modifier.padding(end = 8.dp))
            Text("Cerrar sesión")
        }
    }
}
