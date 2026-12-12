# Venta Gestión — Guía de pruebas locales

Esta entrega conserva los dos proyectos y sus paquetes originales:

- `VentaGestion/`: aplicación Android nativa Kotlin + Jetpack Compose.
- `VentaGestionBackend/`: API REST Spring Boot + MySQL.

Room continúa en Android como caché local. La fuente principal de ventas, usuarios, revisiones y auditoría es MySQL a través del backend.

## 1. Requisitos

- Windows 10/11.
- Android Studio compatible con Android Gradle Plugin 9.4.1 y Android SDK 37.
- JDK 17 o superior (se recomienda JDK 21).
- Docker Desktop con Docker Compose habilitado.
- Conexión a Internet en la primera compilación para descargar Gradle, Maven y dependencias.

## 2. Iniciar MySQL y Spring Boot

1. Abre Docker Desktop y espera a que indique que está iniciado.
2. Abre `VentaGestionBackend/`.
3. Ejecuta `iniciar_backend_local.bat` con doble clic.
   - El script levanta MySQL 8.4 mediante `compose.yaml`.
   - Espera hasta que MySQL responda.
   - Ejecuta el backend con el perfil `local`.
4. Espera el mensaje de Spring Boot indicando que Tomcat inició en el puerto `8080`.

También puedes ejecutar los pasos manualmente desde PowerShell, dentro de `VentaGestionBackend/`:

```powershell
docker compose up -d mysql
$env:SPRING_PROFILES_ACTIVE = "local"
.\mvnw.cmd spring-boot:run
```

La API queda en `http://localhost:8080`. Las tablas se crean/actualizan automáticamente con JPA (`ddl-auto=update`).

### Credenciales de la base local

- Host: `127.0.0.1`
- Puerto: `3306`
- Base de datos: `venta_gestion`
- Usuario: `root`
- Contraseña: `venta_local_2026`

Son credenciales exclusivamente de demostración local. No uses esta configuración en producción ni expongas el puerto 3306 a Internet.

### Cuentas iniciales de prueba

| Rol | Usuario | Contraseña |
|---|---|---|
| Administrador | `admin` | `admin123` |
| Supervisor | `supervisor` | `super123` |
| Vendedor | `vendedor` | `vendedor123` |

El usuario `vendedor` queda asignado al `supervisor`. El inicializador solo crea estas cuentas y convenios si todavía no existen; no reemplaza usuarios ni contraseñas existentes.

## 3. Ejecutar la app Android

1. Mantén el backend ejecutándose.
2. Abre Android Studio.
3. Selecciona **Open** y abre la carpeta `VentaGestion/` (no la carpeta padre del ZIP).
4. Espera la sincronización de Gradle. La primera sincronización requiere Internet.
5. Inicia un emulador Android (API 35 o superior recomendado, compatible con el SDK del proyecto).
6. Ejecuta la configuración `app`.

La app usa `http://10.0.2.2:8080/`, que permite que el emulador Android acceda al `localhost` del computador.

### Usar un teléfono Android físico

- Conecta el teléfono y el computador a la misma red Wi-Fi.
- Obtén la IPv4 local del computador con `ipconfig`.
- En `VentaGestion/app/src/main/java/com/example/ventagestion2/data/remote/RetrofitClient.kt`, cambia `BASE_URL` por `http://IP_DEL_PC:8080/`.
- Permite conexiones entrantes al puerto TCP 8080 en el Firewall de Windows para la red privada.
- La conexión HTTP sin TLS está habilitada solo para facilitar estas pruebas locales. Para producción se debe usar HTTPS.

## 4. Flujo recomendado de pruebas

1. Inicia sesión como `vendedor`.
2. Registra una venta, selecciona convenio, ingresa código de autorización y adjunta una imagen JPG, PNG o WEBP de hasta 8 MB.
3. Comprueba que la venta aparezca en la lista del vendedor.
4. Cierra sesión e ingresa como `supervisor`.
5. Abre revisión de ventas: verifica cliente, código, observación e imagen del comprobante. Busca por cliente, número o código.
6. Prueba aprobar, observar y rechazar ventas. Observar y rechazar requieren comentario.
7. Vuelve a iniciar sesión como `vendedor` y confirma el nuevo estado y los cambios del historial.
8. Inicia sesión como `admin` para consultar usuarios y todas las ventas.
9. Abre Reportes con `admin` o `supervisor`: se consulta la UF desde la API REST externa de Mindicador y se muestra el equivalente del monto aprobado en UF. Esta tarjeta requiere Internet.

## 5. Documentación técnica de la API

Todas las rutas requieren `Authorization: Bearer <token>` salvo `POST /api/auth/login`. El token se obtiene al iniciar sesión y la app lo conserva durante la sesión. Los roles y la propiedad de cada venta se verifican también en Spring Security/servicios; no basta con ocultar botones en Android.

| Método | Ruta | Acceso / propósito |
|---|---|---|
| POST | `/api/auth/login` | Público: autenticar y emitir JWT. |
| GET | `/api/auth/me` | Obtener perfil de la sesión. |
| POST | `/api/ventas` | Vendedor: crear una venta. |
| GET | `/api/ventas/mis-ventas` | Vendedor: consultar sus ventas. |
| PUT / DELETE | `/api/ventas/{id}` | Vendedor propietario: editar venta en borrador/observada o eliminar borrador. |
| POST | `/api/ventas/{id}/enviar` | Vendedor propietario: enviar a revisión. |
| GET | `/api/ventas` | Administrador: consultar todas las ventas. |
| GET | `/api/revisiones/pendientes` | Supervisor: ventas pendientes de revisión. |
| GET | `/api/revisiones/ventas` | Supervisor: ventas asignadas, de cualquier estado. |
| POST | `/api/revisiones/{id}` | Supervisor asignado: aprobar, observar o rechazar. |
| POST | `/api/archivos` | Vendedor/administrador: subir comprobante JPG, PNG o WEBP (máx. 8 MB). |
| GET | `/api/archivos/{nombre}` | Usuario autenticado: obtener comprobante. |
| GET | `/api/historial/movimientos` | Auditoría de cambios visible según el rol autenticado. |
| GET | `/api/usuarios` | Administrador: listar usuarios. |
| POST | `/api/usuarios` | Administrador: crear usuario. |
| PUT / PATCH / DELETE | `/api/usuarios/...` | Administrador: actualizar usuarios, activar/desactivar, asignar/quitar supervisor; el cambio de contraseña permite al usuario autenticado actualizar la propia o al administrador gestionar otra cuenta. |
| GET | `/api/usuarios/mis-vendedores` | Supervisor: consultar sus vendedores. |
| GET | `/api/convenios` | Usuario autenticado: catálogo activo de convenios. |

La app también consume la API REST externa `https://mindicador.cl/api/uf` en la pantalla Reportes. Este consumo se realiza desde Android con un cliente Retrofit separado, por lo que no requiere JWT del backend.

## 6. Pruebas automatizadas

Backend, desde `VentaGestionBackend/`:

```powershell
.\mvnw.cmd test
```

La prueba de contexto usa H2 en memoria. Las cuentas locales de demostración se crean solo con el perfil `local`, no con el perfil `test`.

Android, desde `VentaGestion/`:

```powershell
.\gradlew.bat testDebugUnitTest
```

## 7. Generar APK Release firmado

La firma no guarda contraseñas dentro del proyecto. El tipo `release` acepta estas variables de entorno:

- `VG_RELEASE_STORE_FILE`
- `VG_RELEASE_STORE_PASSWORD`
- `VG_RELEASE_KEY_ALIAS`
- `VG_RELEASE_KEY_PASSWORD`

Primero crea tu propia llave desde una terminal ubicada en `VentaGestion/`:

```powershell
keytool -genkeypair -v -keystore venta-gestion-release.jks -alias venta-gestion -keyalg RSA -keysize 2048 -validity 10000
```

Guarda el archivo `.jks` en un lugar privado y respalda la llave. En PowerShell, define los datos de esa llave en la sesión actual y genera el APK:

```powershell
$env:VG_RELEASE_STORE_FILE = "C:\ruta\privada\venta-gestion-release.jks"
$env:VG_RELEASE_STORE_PASSWORD = "TU_PASSWORD_DEL_KEYSTORE"
$env:VG_RELEASE_KEY_ALIAS = "venta-gestion"
$env:VG_RELEASE_KEY_PASSWORD = "TU_PASSWORD_DE_LA_LLAVE"
.\gradlew.bat :app:assembleRelease
```

El APK firmado se genera en `app/build/outputs/apk/release/app-release.apk`. No compartas el `.jks` ni sus contraseñas. Si no defines las cuatro variables, Gradle advierte que el APK Release será sin firma.

## 8. Datos y limpieza

- MySQL conserva datos en el volumen Docker `venta_gestion_mysql`.
- Los comprobantes cargados se almacenan en `VentaGestionBackend/uploads/comprobantes/`.
- Room mantiene una caché local. Al iniciar sesión, se refresca desde el servidor y se eliminan los registros locales heredados que podrían tener IDs diferentes a los de MySQL; los datos de MySQL no se eliminan. La migración de Room a la versión 3 conserva el esquema y ejecuta esta limpieza controlada al autenticar.
- Para detener MySQL: `docker compose down`.
- Para borrar también la base y todos los datos de prueba: `docker compose down -v`. **Este último comando elimina permanentemente el volumen local.**

## 9. Limitaciones de esta validación

La estructura y las rutas fueron revisadas y se hicieron cambios de integración, pero la compilación no pudo completarse en el entorno donde se preparó este ZIP: el wrapper Gradle no pudo descargar Gradle 9.6.0 y el wrapper Maven no pudo descargar Maven 3.10.1 por falta de acceso DNS a sus servidores. Por eso no se afirma que el build haya pasado aquí. La primera sincronización/compilación debe completarse en tu computador con Internet y Android SDK configurado.
