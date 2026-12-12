# Venta Gestión

Aplicación móvil Android para registrar, administrar, revisar y consultar ventas, convenios, usuarios y movimientos de un equipo comercial. El sistema está compuesto por una aplicación Android nativa y un backend REST desarrollado con Spring Boot y MySQL.

> **Estado de esta entrega:** se incorporó el rol `AUDITOR` con permisos de consulta acotados, se añadieron pruebas unitarias para la interpretación de roles y la matriz de permisos, y se documentó la configuración. Antes de entregar, deben ejecutarse las pruebas en el entorno del equipo y comprobarse los requisitos de recursos nativos y cobertura indicados al final.

## Integrantes

- Integrante 1: **[Completar nombre y apellido]**
- Integrante 2: **[Completar nombre y apellido]**

Completar los nombres reales antes de publicar el repositorio.

## Funcionalidades

### Aplicación Android

- Inicio de sesión conectado al backend.
- Gestión de usuarios y perfiles, con roles diferenciados.
- Panel principal según el rol.
- Catálogo y consulta de convenios.
- Registro y consulta de ventas.
- Envío de ventas a revisión.
- Revisión de ventas por supervisores: aprobar, observar o rechazar.
- Asignación de vendedores a supervisores.
- Historial de movimientos.
- Reportes de ventas y consulta del valor de la UF.
- Persistencia local mediante Room y sincronización con servicios REST.
- Interfaz implementada con Kotlin y Jetpack Compose bajo una organización MVVM.

### Roles

| Rol | Responsabilidades principales |
|---|---|
| `ADMINISTRADOR` | Administración general, usuarios, asignaciones, ventas, historial y reportes. |
| `SUPERVISOR` | Revisión de ventas asignadas, consulta de ventas del equipo, historial y reportes del equipo. |
| `VENDEDOR` | Registro y consulta de sus ventas, envío a revisión, convenios e historial propio. |
| `AUDITOR` | Consulta de historial de movimientos y catálogo de convenios. No registra, modifica, aprueba ni administra ventas o usuarios. |

El rol `AUDITOR` se incorporó en la aplicación y en el enum del backend. Sus permisos se limitaron deliberadamente a lectura del historial y consulta del catálogo. No debe recibir permisos de administración ni de revisión.

## Tecnologías

- Android: Kotlin, Jetpack Compose, Navigation Compose y ViewModel.
- Arquitectura móvil: MVVM.
- Persistencia local: Room.
- Comunicación HTTP: Retrofit y OkHttp.
- Backend: Java y Spring Boot.
- Persistencia del backend: MySQL 8.4.
- Autenticación: token JWT.
- Contenedores para base de datos: Docker Compose.
- Pruebas: JUnit y pruebas instrumentadas de Compose.

## API y endpoints

Los endpoints se encuentran bajo la ruta base `http://localhost:8080`. Desde el emulador Android estándar, la dirección del computador anfitrión suele ser `http://10.0.2.2:8080`.

### Microservicios propios

| Método | Endpoint | Uso |
|---|---|---|
| POST | `/api/auth/login` | Iniciar sesión y obtener token. |
| GET | `/api/auth/me` | Obtener el perfil autenticado. |
| GET | `/api/usuarios` | Listar usuarios (según autorización). |
| POST | `/api/usuarios` | Crear usuario. |
| GET | `/api/usuarios/{id}` | Consultar usuario. |
| PUT | `/api/usuarios/{id}` | Actualizar usuario. |
| PUT | `/api/usuarios/{id}/password` | Cambiar contraseña. |
| PATCH | `/api/usuarios/{id}/activar` | Activar usuario. |
| PATCH | `/api/usuarios/{id}/desactivar` | Desactivar usuario. |
| PUT | `/api/usuarios/{vendedorId}/supervisor` | Asignar supervisor. |
| DELETE | `/api/usuarios/{id}/supervisor` | Quitar supervisor. |
| GET | `/api/usuarios/mis-vendedores` | Consultar vendedores del supervisor autenticado. |
| GET | `/api/convenios` | Listar convenios. |
| GET | `/api/convenios/{id}` | Consultar convenio. |
| GET | `/api/convenios/buscar` | Buscar convenios. |
| GET | `/api/convenios/categoria/{categoria}` | Filtrar por categoría. |
| POST | `/api/convenios` | Crear convenio (administración). |
| PUT | `/api/convenios/{id}` | Actualizar convenio (administración). |
| PATCH | `/api/convenios/{id}/desactivar` | Desactivar convenio. |
| POST | `/api/ventas` | Registrar venta. |
| PUT | `/api/ventas/{ventaId}` | Actualizar venta. |
| GET | `/api/ventas/mis-ventas` | Consultar ventas propias. |
| GET | `/api/ventas` | Consultar ventas autorizadas para el usuario. |
| GET | `/api/ventas/{ventaId}` | Consultar detalle de venta. |
| DELETE | `/api/ventas/{ventaId}` | Eliminar venta (según autorización). |
| POST | `/api/ventas/{ventaId}/enviar` | Enviar venta a revisión. |
| GET | `/api/revisiones/pendientes` | Consultar revisiones pendientes. |
| GET | `/api/revisiones/ventas` | Consultar ventas asignadas para revisión. |
| POST | `/api/revisiones/{ventaId}` | Resolver revisión de venta. |
| GET | `/api/historial/movimientos` | Consultar movimientos visibles para el usuario. |
| GET | `/api/historial/movimientos/venta/{ventaId}` | Consultar movimientos de una venta autorizada. |
| GET | `/api/historial/ventas` | Consultar historial de ventas. |
| POST | `/api/archivos` | Subir archivo/comprobante. |
| GET | `/api/archivos/{nombre}` | Obtener archivo/comprobante. |
| GET | `/api/reportes/general` | Consultar resumen general (administrador y auditor según autorización del backend). |
| GET | `/api/reportes/mis-ventas` | Consultar resumen personal del vendedor. |

La autorización efectiva depende de las reglas de seguridad de cada controlador y del usuario autenticado. No se debe asumir que todos los roles pueden utilizar todos los endpoints.

### API externa

- **Mindicador:** `https://mindicador.cl/api/uf`
- Uso: consulta del valor de la UF que se presenta en el módulo de reportes.

## Requisitos previos

- Android Studio compatible con el proyecto.
- JDK 17 (se recomienda utilizar el JBR incluido en Android Studio).
- Android SDK configurado según `compileSdk` del proyecto.
- Docker Desktop con Docker Compose.
- Para compilar el backend manualmente: utilizar el Maven Wrapper incluido.
- Emulador Android o dispositivo físico.

## Configuración y ejecución

### 1. Base de datos

Desde una terminal, ingresar a la carpeta del backend:

```powershell
cd VentaGestionBackend
docker compose up -d mysql
docker compose ps
```

La configuración de desarrollo del contenedor utiliza MySQL 8.4, base de datos `venta_gestion` y puerto `3306`. Para un entorno real, cambiar las credenciales de desarrollo y no publicar secretos.

### Construcción de la base de datos desde cero

En una instalación nueva, Docker Compose crea la base `venta_gestion`. Al iniciar Spring Boot con el perfil `local`, Hibernate (`ddl-auto=update`) genera las tablas a partir de las entidades JPA. La entidad `Usuario` define `rol` como `VARCHAR(20)`, por lo que admite `ADMINISTRADOR`, `SUPERVISOR`, `VENDEDOR` y `AUDITOR`. Además, `DatabaseRoleColumnInitializer` comprueba al iniciar el backend que la columna `usuarios.rol` sea `VARCHAR(20)`: esto evita el error MySQL `Data truncated for column 'rol'` y adapta instalaciones anteriores que tuvieran esa columna como `ENUM`.

Para preparar una instalación limpia:

```powershell
cd VentaGestionBackend
docker compose up -d
.\mvnw.cmd spring-boot:run
```

La primera ejecución del backend crea las tablas. En los siguientes inicios, el volumen Docker conserva los datos. Para una computadora nueva se crea una base vacía; los datos del computador original deben trasladarse mediante un respaldo SQL si también se necesitan. No ejecutar `docker compose down -v`, porque elimina el volumen persistente.


### 2. Backend Spring Boot

En otra terminal:

```powershell
cd VentaGestionBackend
.\mvnw.cmd spring-boot:run
```

El backend queda configurado para escuchar en el puerto `8080`, salvo que se cambie `SERVER_PORT`.

Verificar que MySQL esté saludable antes de iniciar el backend. La configuración de conexión se encuentra en `src/main/resources/application-local.properties` y puede complementarse con las variables de entorno descritas en `.env.example`.

### 3. Aplicación Android

1. Abrir en Android Studio la carpeta raíz que contiene `settings.gradle.kts`.
2. Esperar la sincronización de Gradle.
3. Verificar que `RetrofitClient` apunte al backend correcto.
4. Para el emulador Android estándar, usar la dirección del host `10.0.2.2` en lugar de `localhost`.
5. Ejecutar la configuración `app` en un emulador o dispositivo conectado.

Para compilar desde PowerShell en la raíz del proyecto:

```powershell
.\gradlew.bat :app:assembleDebug
```

El APK debug se genera normalmente en:

```text
app\build\outputs\apk\debug\app-debug.apk
```

### 4. Pruebas

Desde la raíz del proyecto:

```powershell
.\gradlew.bat :app:testDebugUnitTest
.\gradlew.bat :app:compileDebugAndroidTestKotlin
.\gradlew.bat :app:connectedDebugAndroidTest
```

Las pruebas instrumentadas requieren un emulador iniciado o un dispositivo conectado.

Para las pruebas del backend:

```powershell
cd VentaGestionBackend
.\mvnw.cmd test
```

## Firma del APK

El módulo Android contempla la firma `release` mediante estas variables de entorno:

- `VG_RELEASE_STORE_FILE`
- `VG_RELEASE_STORE_PASSWORD`
- `VG_RELEASE_KEY_ALIAS`
- `VG_RELEASE_KEY_PASSWORD`

Configurar los valores localmente en el entorno de compilación y ejecutar:

```powershell
.\gradlew.bat :app:assembleRelease
```

El APK release se genera normalmente en:

```text
app\build\outputs\apk\release\app-release.apk
```

**Seguridad:** el archivo de clave privada `.jks` y sus contraseñas no deben publicarse en un repositorio público. Entregar la clave por el mecanismo privado que indique el docente y documentar en la entrega la ubicación protegida y el procedimiento de firma. El repositorio debe contener únicamente la configuración necesaria, nunca las contraseñas.

## Estructura principal

```text
.
├── app/
│   └── src/
│       ├── main/
│       │   ├── java/com/example/ventagestion2/
│       │   │   ├── data/          # Room, Retrofit y repositorios
│       │   │   ├── domain/        # Modelos, permisos y contratos
│       │   │   ├── ui/            # Compose, pantallas y navegación
│       │   │   ├── viewmodel/     # Estado y lógica de presentación
│       │   │   └── utils/
│       │   └── ...
│       ├── test/                  # Pruebas unitarias locales
│       └── androidTest/           # Pruebas instrumentadas
├── VentaGestionBackend/
│   └── src/
│       ├── main/java/             # Controladores, servicios y entidades
│       └── test/java/             # Pruebas backend
├── Keys/                          # Material de firma local; mantener privado
├── README.md
├── build.gradle.kts
└── settings.gradle.kts
```

## Pruebas unitarias añadidas en esta actualización

Se agregaron pruebas JUnit para:

- Reconocer los cuatro roles, incluyendo `AUDITOR`.
- Normalizar espacios y alias de roles existentes.
- Rechazar roles desconocidos.
- Verificar que `AUDITOR` tenga acceso al historial, pero no a operaciones de escritura.
- Verificar que vendedor, supervisor y administrador conserven permisos principales.

Los archivos se encuentran en:

```text
app/src/test/java/com/example/ventagestion2/domain/model/RolUsuarioTest.kt
app/src/test/java/com/example/ventagestion2/domain/security/PermissionManagerTest.kt
```

Estas pruebas nuevas no reemplazan ni eliminan las pruebas preexistentes. La ejecución real debe comprobarse en el equipo de desarrollo.

## Pendientes de verificación para la EFT

Antes de considerar el proyecto listo para evaluación, verificar y documentar:

1. **Cuatro roles:** probar inicio de sesión y restricciones reales de cada rol, incluyendo `AUDITOR`, en Android y backend.
2. **Dos recursos nativos:** la pauta solicita acceso funcional a al menos dos recursos nativos del dispositivo. La presencia de permisos de Internet o red no satisface este requisito por sí sola. Identificar e implementar los recursos que correspondan al caso de uso y demostrar su funcionamiento.
3. **Cobertura de pruebas:** la pauta solicita al menos 80% de cobertura de la lógica. Las pruebas agregadas aquí no demuestran por sí solas ese porcentaje. Generar un informe de cobertura y ampliar pruebas de ViewModel/Repository hasta alcanzar el umbral.
4. **APK firmado:** compilar y verificar el APK release con la clave del equipo.
5. **GitHub y Trello:** comprobar repositorio público, commits atribuibles a cada integrante y evidencias de planificación.
6. **Defensa:** probar la ejecución completa en el computador del laboratorio, con base de datos, backend y aplicación funcionando.

## Colaboración y control de versiones

Mantener commits descriptivos y realizados por cada integrante. Incorporar en Trello evidencias de tareas, responsables, estados y planificación. Antes de la fecha límite, revisar que el repositorio público contenga el código fuente móvil, el backend y este README.
