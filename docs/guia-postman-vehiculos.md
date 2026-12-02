# Guía de Postman: vehículos

Esta guía cubre las operaciones CRUD de vehículos. Para configurar Postman y
probar el registro o inicio de sesión, consulta la
[guía general de Postman](./guia-postman.md). Para lecturas del odómetro,
categorías y reglas, consulta la
[guía de mantenimiento](./guia-postman-mantenimiento.md).

## Requisitos

1. Inicia la API desde la raíz del proyecto con `./mvnw spring-boot:run`.
2. Usa el environment local de Postman con estas variables:

| Variable | Valor inicial |
| --- | --- |
| `baseUrl` | `http://localhost:8094` |
| `accessToken` | (vacío) |
| `vehicleId` | (vacío) |

3. Registra un usuario o inicia sesión en `{{baseUrl}}/api/auth/iniciar-sesion`.
   Guarda el token de la respuesta en `accessToken`.

Las rutas de vehículos requieren `Authorization: Bearer {{accessToken}}`.
El usuario propietario se obtiene del JWT: no se incluye `usuarioId` en las
solicitudes. Cada usuario solo puede listar y administrar sus propios vehículos.

## Crear un vehículo

- **Método:** `POST`
- **URL:** `{{baseUrl}}/api/vehiculos`
- **Authorization:** Bearer Token → `{{accessToken}}`
- **Headers:** `Content-Type: application/json`, `Accept: application/json`
- **Body:** raw → JSON

```json
{
  "alias": "Vehículo diario",
  "marca": "Ford",
  "modelo": "Ranger",
  "anio": 2005,
  "especificacionMotor": "2.3 L",
  "transmision": "Automática",
  "vin": "1FTXXXXXXX",
  "placa": "ABC123",
  "unidadOdometro": "KILOMETROS",
  "odometroActual": 125,
  "activo": true
}
```

`marca`, `modelo`, `anio`, `unidadOdometro`, `odometroActual` y `activo` son
obligatorios. El año debe ser 1886 o posterior; el odómetro debe ser cero o
mayor. Los campos opcionales tienen estos límites: `alias` 80 caracteres,
`especificacionMotor` 100, `transmision` 40, `vin` 30 y `placa` 20.
`unidadOdometro` acepta `KILOMETROS` o `MILLAS`.

La respuesta es **201 Created** y contiene el vehículo creado dentro de
`data`. En **Scripts → Post-response** puedes guardar su ID para las demás
solicitudes:

```javascript
const respuesta = pm.response.json();

if (respuesta.meta?.status === "SUCCESS" && respuesta.data?.id) {
  pm.environment.set("vehicleId", respuesta.data.id);
}
```

## Listar vehículos

- **Método:** `GET`
- **URL:** `{{baseUrl}}/api/vehiculos`
- **Authorization:** Bearer Token → `{{accessToken}}`

Devuelve únicamente los vehículos del usuario autenticado. La respuesta es
**200 OK**, con una lista en `data` y el número de resultados en
`meta.count`.

## Obtener un vehículo

- **Método:** `GET`
- **URL:** `{{baseUrl}}/api/vehiculos/{{vehicleId}}`
- **Authorization:** Bearer Token → `{{accessToken}}`

Devuelve **200 OK** si el vehículo pertenece al usuario autenticado. Si el ID
no existe o pertenece a otro usuario, responde **404 Not Found**.

## Actualizar un vehículo

- **Método:** `PUT`
- **URL:** `{{baseUrl}}/api/vehiculos/{{vehicleId}}`
- **Authorization:** Bearer Token → `{{accessToken}}`
- **Headers:** `Content-Type: application/json`, `Accept: application/json`
- **Body:** raw → JSON

Envía el objeto completo del vehículo, con el mismo formato y validaciones que
en la creación. Por ejemplo, para cambiar marca y odómetro:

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
  "odometroActual": 250,
  "activo": true
}
```

La respuesta es **200 OK** con el vehículo actualizado en `data`. Si el
vehículo no existe o no pertenece al usuario, responde **404 Not Found**.

## Eliminar un vehículo

- **Método:** `DELETE`
- **URL:** `{{baseUrl}}/api/vehiculos/{{vehicleId}}`
- **Authorization:** Bearer Token → `{{accessToken}}`

La respuesta **204 No Content** confirma que se eliminó. Si el vehículo no
existe o pertenece a otro usuario, responde **404 Not Found**.

## Formato de respuesta y errores

Las respuestas exitosas de lectura, creación y actualización usan el formato
`ApiResponse`. El objeto en `data` contiene `id`, `usuarioId`, los datos del
vehículo, `creadoEn` y `actualizadoEn`.

| HTTP | Código | Significado |
| --- | --- | --- |
| `400 Bad Request` | `VALIDATION_ERROR` | Datos faltantes o inválidos; `error.details` indica los campos. |
| `401 Unauthorized` | `AUTHENTICATION_REQUIRED` | Falta un token válido o expiró. |
| `401 Unauthorized` | `AUTH_USER_NOT_FOUND` | El usuario asociado al token ya no existe. |
| `404 Not Found` | `VEHICLE_NOT_FOUND` | No existe el vehículo o no pertenece al usuario autenticado. |
