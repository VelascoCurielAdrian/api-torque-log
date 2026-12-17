# Guía de Postman: usuarios

Esta guía cubre la administración de usuarios de un taller. Para configurar
Postman y probar el registro o inicio de sesión, consulta la
[guía general de Postman](./guia-postman.md).

## Requisitos

1. Inicia la API desde la raíz del proyecto con `./mvnw spring-boot:run`.
2. Usa el environment local de Postman con estas variables:

| Variable | Valor inicial |
| --- | --- |
| `baseUrl` | `http://localhost:8094` |
| `accessToken` | (vacío) |
| `userId` | (vacío) |

3. Inicia sesión con una cuenta `ADMIN` o `SUPER_ADMIN` en
   `{{baseUrl}}/api/auth/iniciar-sesion` y guarda el token en `accessToken`.

Todas las rutas requieren `Authorization: Bearer {{accessToken}}`. Solo los
roles `ADMIN` y `SUPER_ADMIN` pueden usarlas; cualquier otro rol recibe
**403 Forbidden**. Los usuarios solo ven y administran cuentas de su propio taller.

## Listar usuarios

- **Método:** `GET`
- **URL:** `{{baseUrl}}/api/usuarios`
- **Authorization:** Bearer Token → `{{accessToken}}`

Devuelve **200 OK** con los usuarios del taller ordenados por nombre, incluidos
los desactivados. El número de resultados está en `meta.count`.

## Obtener un usuario

- **Método:** `GET`
- **URL:** `{{baseUrl}}/api/usuarios/{{userId}}`
- **Authorization:** Bearer Token → `{{accessToken}}`

Devuelve **200 OK**. Si el ID no existe o pertenece a otro taller, responde
**404 Not Found** con `USER_NOT_FOUND`.

## Dar de alta un usuario

- **Método:** `POST`
- **URL:** `{{baseUrl}}/api/usuarios`
- **Authorization:** Bearer Token → `{{accessToken}}`
- **Headers:** `Content-Type: application/json`, `Accept: application/json`
- **Body:** raw → JSON

```json
{
  "nombreCompleto": "Ana López",
  "correo": "ana.lopez@taller.com",
  "contrasena": "contrasena123",
  "rol": "ADMIN"
}
```

Todos los campos son obligatorios. `contrasena` debe tener entre 8 y 72
caracteres. `rol` acepta `ADMIN` o `SUPER_ADMIN`. El usuario se crea en el taller
del administrador autenticado y queda activo.

La respuesta es **201 Created**. En **Scripts → Post-response** puedes guardar su ID:

```javascript
const respuesta = pm.response.json();

if (respuesta.meta?.status === "SUCCESS" && respuesta.data?.id) {
  pm.environment.set("userId", respuesta.data.id);
}
```

Si el correo ya está registrado, responde **409 Conflict** con
`AUTH_EMAIL_ALREADY_REGISTERED`. Un `ADMIN` que intente crear un `SUPER_ADMIN`
recibe **403 Forbidden** con `USER_FORBIDDEN`.

## Actualizar un usuario

- **Método:** `PUT`
- **URL:** `{{baseUrl}}/api/usuarios/{{userId}}`
- **Authorization:** Bearer Token → `{{accessToken}}`
- **Headers:** `Content-Type: application/json`, `Accept: application/json`
- **Body:** raw → JSON

```json
{
  "nombreCompleto": "Ana López Ruiz",
  "correo": "ana.lopez@taller.com",
  "rol": "ADMIN"
}
```

La contraseña no se modifica con esta ruta. La respuesta es **200 OK** con el
usuario actualizado. Las mismas reglas de rol y de correo único aplican.

## Desactivar un usuario

- **Método:** `PATCH`
- **URL:** `{{baseUrl}}/api/usuarios/{{userId}}/desactivar`
- **Authorization:** Bearer Token → `{{accessToken}}`

Marca la cuenta como inactiva sin borrarla. Responde **200 OK** con `activo: false`.

Efectos:

- La cuenta no puede iniciar sesión (`AUTH_INVALID_CREDENTIALS`).
- Un token que ya tenía deja de funcionar en cualquier ruta
  (`AUTH_USER_NOT_FOUND`, 401), aunque no haya expirado.

Un usuario no puede desactivar su propia cuenta: responde **409 Conflict** con
`USER_SELF_DEACTIVATION`.

## Reactivar un usuario

- **Método:** `PATCH`
- **URL:** `{{baseUrl}}/api/usuarios/{{userId}}/activar`
- **Authorization:** Bearer Token → `{{accessToken}}`

Vuelve a dejar la cuenta activa. Responde **200 OK** con `activo: true`.

## Formato de respuesta y errores

Las respuestas usan el formato `ApiResponse`. El objeto en `data` contiene `id`,
`tallerNombre`, `rol`, `nombreCompleto`, `correo`, `activo`, `creadoEn` y
`actualizadoEn`. Nunca incluye la contraseña ni su hash.

| HTTP | Código | Significado |
| --- | --- | --- |
| `400 Bad Request` | `VALIDATION_ERROR` | Datos faltantes o inválidos; `error.details` indica los campos. |
| `401 Unauthorized` | `AUTHENTICATION_REQUIRED` | Falta un token válido o expiró. |
| `401 Unauthorized` | `AUTH_USER_NOT_FOUND` | El usuario del token no existe o está desactivado. |
| `403 Forbidden` | `USER_FORBIDDEN` | El rol del usuario no permite la operación. |
| `404 Not Found` | `USER_NOT_FOUND` | No existe el usuario o pertenece a otro taller. |
| `409 Conflict` | `AUTH_EMAIL_ALREADY_REGISTERED` | El correo ya está registrado. |
| `409 Conflict` | `USER_SELF_DEACTIVATION` | Intento de desactivar la propia cuenta. |
