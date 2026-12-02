# Guía para probar la API con Postman

Para los ejemplos CRUD detallados, consulta las guías de
[vehículos](./guia-postman-vehiculos.md) y
[mantenimiento](./guia-postman-mantenimiento.md).

## Preparar el entorno

1. Inicia la aplicación desde la raíz del proyecto con `./mvnw spring-boot:run`.
2. En Postman, crea un environment, por ejemplo `Torque Log local`.
3. Agrega estas variables:

| Variable | Valor inicial |
| --- | --- |
| `baseUrl` | `http://localhost:8094` |
| `accessToken` | (vacío) |

El puerto se configura con `SERVER_PORT` en `.env`. La aplicación también
necesita PostgreSQL disponible y el esquema creado según `negocio.sql`.

## Registro

- **Método:** `POST`
- **URL:** `{{baseUrl}}/api/auth/registro`
- **Headers:** `Content-Type: application/json`, `Accept: application/json`
- **Auth:** No Auth
- **Body:** raw → JSON

```json
{
  "nombreCompleto": "Ada Lovelace",
  "correo": "ada@example.com",
  "contrasena": "ClaveSegura123"
}
```

La contraseña debe tener entre 8 y 72 caracteres. Una respuesta exitosa tiene
estado **201 Created** y contiene el JWT:

```json
{
  "meta": {
    "status": "SUCCESS",
    "traceId": "identificador-de-traza",
    "timestamp": "2026-11-30T12:00:00Z",
    "count": 1
  },
  "data": {
    "tipoToken": "Bearer",
    "tokenAcceso": "eyJ...",
    "expiraEnSegundos": 900,
    "usuario": {
      "id": 1,
      "nombreCompleto": "Ada Lovelace",
      "correo": "ada@example.com",
      "creadoEn": "2026-11-30T12:00:00Z",
      "actualizadoEn": "2026-11-30T12:00:00Z"
    }
  }
}
```

## Inicio de sesión

- **Método:** `POST`
- **URL:** `{{baseUrl}}/api/auth/iniciar-sesion`
- **Headers:** `Content-Type: application/json`, `Accept: application/json`
- **Auth:** No Auth
- **Body:** raw → JSON

```json
{
  "correo": "ada@example.com",
  "contrasena": "ClaveSegura123"
}
```

Una respuesta exitosa tiene estado **200 OK** y el mismo formato `ApiResponse`
del registro, con un token nuevo.

## Guardar el token automáticamente

En la pestaña **Scripts → Post-response** de las solicitudes de registro e
inicio de sesión, agrega:

```javascript
const respuesta = pm.response.json();

if (respuesta.meta?.status === "SUCCESS" && respuesta.data?.tokenAcceso) {
  pm.environment.set("accessToken", respuesta.data.tokenAcceso);
}
```

Para solicitudes protegidas, selecciona **Authorization → Bearer Token** y usa
`{{accessToken}}` como token. Postman agrega el prefijo `Bearer` al enviar la
petición. No uses `JWT_SECRET` como token; esa clave solo se configura en el
servidor.

## Formato de errores

Los errores usan el envelope compartido: `meta.status` será `ERROR` y el detalle
estará en `error`.

| HTTP | Código | Significado |
| --- | --- | --- |
| `400 Bad Request` | `VALIDATION_ERROR` | Campos faltantes o inválidos; `error.details` indica los campos. |
| `401 Unauthorized` | `AUTH_INVALID_CREDENTIALS` | Correo o contraseña incorrectos. |
| `401 Unauthorized` | `AUTHENTICATION_REQUIRED` | Falta un token válido para una ruta protegida. |
| `409 Conflict` | `AUTH_EMAIL_ALREADY_REGISTERED` | El correo ya está registrado. |

## Vehículos

Las rutas de vehículos requieren el Bearer token obtenido al registrarse o
iniciar sesión. El propietario se determina a partir del `usuario_id` del JWT;
no se envía en el cuerpo de la solicitud.

Para crear un vehículo:

- **Método:** `POST`
- **URL:** `{{baseUrl}}/api/vehiculos`
- **Body:** raw → JSON

```json
{
  "alias": "Vehículo diario",
  "marca": "Ford",
  "modelo": "Ranger",
  "anio": 2024,
  "especificacionMotor": "2.3 L",
  "transmision": "Automática",
  "vin": "1FTXXXXXXX",
  "placa": "ABC123",
  "unidadOdometro": "KILOMETROS",
  "odometroActual": 0,
  "activo": true
}
```

## Rutas disponibles

| Método | Ruta | Acceso |
| --- | --- | --- |
| `POST` | `/api/auth/registro` | Público |
| `POST` | `/api/auth/iniciar-sesion` | Público |
| `GET` | `/api/vehiculos` | Bearer token |
| `POST` | `/api/vehiculos` | Bearer token |
| `GET` | `/api/vehiculos/{id}` | Bearer token, solo propietario |
| `PUT` | `/api/vehiculos/{id}` | Bearer token, solo propietario |
| `DELETE` | `/api/vehiculos/{id}` | Bearer token, solo propietario |
| `GET`, `POST` | `/api/lecturas-odometro` | Bearer token |
| `GET`, `PUT`, `DELETE` | `/api/lecturas-odometro/{id}` | Bearer token, solo propietario |
| `GET`, `POST` | `/api/categorias-mantenimiento` | Bearer token, catálogo compartido |
| `GET`, `PUT`, `DELETE` | `/api/categorias-mantenimiento/{id}` | Bearer token, catálogo compartido |
| `GET`, `POST` | `/api/reglas-mantenimiento` | Bearer token |
| `GET`, `PUT`, `DELETE` | `/api/reglas-mantenimiento/{id}` | Bearer token, solo propietario |
