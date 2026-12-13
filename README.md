# MPAZ Ticket

App Android para reportar y dar seguimiento a problemas de mantención en la **Escuela Escritora Marcela Paz** (salas, baños, patio, gimnasio, etc.).

## Integrantes

- Javier Rodríguez
- Benjamín Trujillo

## Tecnologías

Kotlin · Jetpack Compose · Material Design 3 · MVVM · StateFlow · Navigation Compose · Room · DataStore · Retrofit + Gson · OkHttp · JUnit 4 · MockK · kotlinx-coroutines-test

## Funcionalidades

- Registro, inicio de sesión, recuperación de contraseña con código de 6 dígitos y edición de perfil.
- 4 roles con privilegios diferenciados (`sealed class Rol`):

| Rol | Ve tickets | Crea | Avanza estado | Elimina |
|---|---|---|---|---|
| Docente | Solo los suyos | Sí | No | Solo los suyos |
| Auxiliar | Todos | No | Sí | No |
| Inspector/a | Todos | Sí | No | No |
| Administrador/a | Todos | Sí | Sí | Sí |

- CRUD de tickets contra el microservicio `tickets-service`, con filtro por urgencia y estados Abierto → En Proceso → Cerrado.
- Formularios validados por campo, con ícono y mensaje de error (lógica en `validation/Validaciones.kt`, fuera de la UI).
- Animaciones: transiciones entre pantallas, `AnimatedVisibility`, `animateColorAsState`, `animateContentSize`, `animateItem`.
- Persistencia local: Room (usuarios, tickets, documentos) y DataStore (sesión).
- Recursos nativos: **cámara** (foto de evidencia del ticket, permiso `CAMERA`) y **selector de documentos** del sistema (PDF/Word) con visor de PDF.
- API externa: clima actual de Santiago con Open-Meteo.

## Arquitectura (MVVM)

```
app/src/main/java/com/example/tickets_colegiomarcelapaz/
├── data/        Entidades Room, DAOs, SessionManager (DataStore) y Rol
├── remote/      Interfaces Retrofit, DTOs y RetrofitClient
├── repository/  Une API remota y Room (única fuente de datos para los ViewModel)
├── viewmodel/   Estado de pantalla con StateFlow y manejo de excepciones
├── screens/     Composables (solo dibujan el estado y envían eventos)
├── navigation/  Rutas y NavHost
└── validation/  Reglas de validación de formularios
```

## Endpoints usados

### Propios: `usuarios-service` (`http://10.0.2.2:8081`)

| Método | Ruta |
|---|---|
| POST | `/api/usuarios/registro` |
| POST | `/api/usuarios/login` |
| POST | `/api/usuarios/recuperar` |
| POST | `/api/usuarios/restablecer` |
| GET | `/api/usuarios/{id}` |
| PUT | `/api/usuarios/{id}` |

### Propios: `tickets-service` (`http://10.0.2.2:8082`)

| Método | Ruta |
|---|---|
| GET | `/api/tickets?usuarioId={id}` |
| GET | `/api/tickets/todos` |
| GET | `/api/tickets/{id}` |
| POST | `/api/tickets` |
| PUT | `/api/tickets/{id}` |
| PATCH | `/api/tickets/{id}/estado` |
| DELETE | `/api/tickets/{id}` |

### Externo

| Método | URL |
|---|---|
| GET | `https://api.open-meteo.com/v1/forecast` |

Código de los microservicios: https://github.com/fluffoooVEVO/Backend_TicketsColegioMarcelaPaz

## Cómo ejecutar

1. Levantar los microservicios (ver README del backend): `usuarios-service` en el puerto 8081 y `tickets-service` en el 8082.
2. Abrir este proyecto en Android Studio y esperar el Gradle Sync.
3. Ejecutar la app en un emulador. El emulador llega al computador por `10.0.2.2`.
4. Pruebas unitarias: clic derecho en `app/src/test` y elegir **Run 'Tests in ...'**, o en PowerShell:

```powershell
.\gradlew.bat testDebugUnitTest
```

## APK firmado

- APK: `apk/mpaz-ticket-release.apk`
- Keystore: `app/keystore/mpaz-ticket.jks`
- Las contraseñas del keystore van en `keystore.properties`, que no se sube al repositorio. Ver `keystore.properties.example`.
- La firma se configura en `app/build.gradle.kts` (`signingConfigs.release`).
- Para generarlo: **Build → Generate Signed App Bundle / APK → APK**, elegir el `.jks` y la variante `release`.

## Trabajo colaborativo

- Ramas: `main` (entrega final), `dev` (integración) y `feature/*` (una por funcionalidad, integradas con Pull Request).
- Commits por integrante: pestaña **Insights → Contributors** del repositorio.
- Planificación de tareas en Trello: https://trello.com/b/dWTsPXxB/benjamintrujillo-javier-rodriguez
