# Guía de Postman: mantenimiento

Esta guía cubre lecturas del odómetro, categorías y reglas de mantenimiento.
Para registro e inicio de sesión, consulta la
[guía general de Postman](./guia-postman.md); para crear vehículos, consulta la
[guía de vehículos](./guia-postman-vehiculos.md).

## Preparar el environment

Usa `baseUrl` y `accessToken` configurados en las otras guías. Agrega estas
variables para guardar los IDs durante las pruebas:

| Variable | Valor inicial |
| --- | --- |
| `vehicleId` | ID de un vehículo propio |
| `readingId` | (vacío) |
| `categoryId` | (vacío) |
| `ruleId` | (vacío) |

Todas las rutas de esta guía requieren `Authorization: Bearer {{accessToken}}`.
El token determina qué lecturas y reglas puedes consultar. Las categorías son
un catálogo compartido por los usuarios autenticados.

## Lecturas del odómetro

### Registrar una lectura

- **Método:** `POST`
- **URL:** `{{baseUrl}}/api/lecturas-odometro`
- **Authorization:** Bearer Token → `{{accessToken}}`
- **Headers:** `Content-Type: application/json`, `Accept: application/json`
- **Body:** raw → JSON

```json
{
  "vehiculoId": {{vehicleId}},
  "lectura": 12500,
  "registradaEl": "2026-12-01",
  "notas": "Lectura después de cargar combustible"
}
```

`vehiculoId` y `lectura` son obligatorios; `lectura` debe ser cero o mayor.
`registradaEl` es opcional: si se omite, la API usa la fecha actual. Si se
omite `notas`, queda vacío.

La respuesta es **201 Created**. En **Scripts → Post-response** puedes guardar
el ID devuelto:

```javascript
const respuesta = pm.response.json();

if (respuesta.meta?.status === "SUCCESS" && respuesta.data?.id) {
  pm.environment.set("readingId", respuesta.data.id);
}
```

Al registrar o actualizar una lectura, la API sincroniza
`vehiculos.odometro_actual` con la lectura que tenga la fecha más reciente.
Si varias lecturas tienen la misma fecha, se usa la última creada. Si se
elimina la última lectura y todavía hay otras, se toma la más reciente restante;
si ya no queda historial, se conserva el último odómetro conocido del vehículo.

### Consultar lecturas

- **Todas las lecturas propias:** `GET {{baseUrl}}/api/lecturas-odometro`
- **Filtrar por vehículo propio:** `GET {{baseUrl}}/api/lecturas-odometro?vehiculoId={{vehicleId}}`
- **Obtener una lectura:** `GET {{baseUrl}}/api/lecturas-odometro/{{readingId}}`

Todas requieren Bearer token. Las respuestas son **200 OK**. Las lecturas se
ordenan por fecha descendente y, en caso de empate, por creación descendente.
Si el ID de vehículo o lectura no existe o no pertenece al usuario autenticado,
la API responde **404 Not Found**.

### Actualizar una lectura

- **Método:** `PUT`
- **URL:** `{{baseUrl}}/api/lecturas-odometro/{{readingId}}`
- **Authorization:** Bearer Token → `{{accessToken}}`
- **Body:** raw → JSON

Envía el objeto completo, incluyendo `vehiculoId`, `lectura` y opcionalmente
`registradaEl` y `notas`. El vehículo de destino debe pertenecer al usuario.
La respuesta es **200 OK**.

### Eliminar una lectura

- **Método:** `DELETE`
- **URL:** `{{baseUrl}}/api/lecturas-odometro/{{readingId}}`
- **Authorization:** Bearer Token → `{{accessToken}}`

La respuesta es **204 No Content**. Si era la lectura más reciente, se
recalcula el odómetro con la lectura restante más nueva.

## Categorías de mantenimiento

Las categorías forman un catálogo compartido; cualquier usuario autenticado
puede consultarlo y administrarlo.

| Operación | Método y URL |
| --- | --- |
| Listar | `GET {{baseUrl}}/api/categorias-mantenimiento` |
| Obtener | `GET {{baseUrl}}/api/categorias-mantenimiento/{{categoryId}}` |
| Crear | `POST {{baseUrl}}/api/categorias-mantenimiento` |
| Actualizar | `PUT {{baseUrl}}/api/categorias-mantenimiento/{{categoryId}}` |
| Eliminar | `DELETE {{baseUrl}}/api/categorias-mantenimiento/{{categoryId}}` |

Crear y actualizar requieren Bearer token, `Content-Type: application/json` y
un body como este:

```json
{
  "nombre": "Motor",
  "nombreIcono": "engine"
}
```

`nombre` es obligatorio y admite hasta 60 caracteres. `nombreIcono` es
opcional y admite hasta 40. Crear devuelve **201 Created**; actualizar devuelve
**200 OK** y eliminar devuelve **204 No Content**. No se puede eliminar una
categoría asociada a una regla o a un registro de servicio; la API responde
**409 Conflict**.

## Reglas de mantenimiento

### Crear una regla recurrente

- **Método:** `POST`
- **URL:** `{{baseUrl}}/api/reglas-mantenimiento`
- **Authorization:** Bearer Token → `{{accessToken}}`
- **Headers:** `Content-Type: application/json`, `Accept: application/json`
- **Body:** raw → JSON

```json
{
  "vehiculoId": {{vehicleId}},
  "categoriaId": {{categoryId}},
  "nombreTarea": "Cambio de aceite",
  "descripcion": "Aceite y filtro",
  "tipoRegla": "RECURRENTE",
  "intervaloDistancia": 5000,
  "intervaloMeses": 6,
  "distanciaAviso": 1000,
  "diasAviso": 30,
  "ultimoServicioOdometro": 10000,
  "ultimaFechaServicio": "2026-10-01",
  "odometroObjetivo": null,
  "fechaObjetivo": null,
  "prioridad": "NORMAL",
  "activo": true
}
```

`vehiculoId`, `nombreTarea`, `tipoRegla`, `distanciaAviso`, `diasAviso`,
`prioridad` y `activo` son obligatorios. `categoriaId` y los datos de servicio
u objetivo son opcionales. La categoría, si se indica, debe existir; el vehículo
debe pertenecer al usuario autenticado.

`tipoRegla` acepta `RECURRENTE` o `UNICA`. Una regla recurrente requiere
`intervaloDistancia`, `intervaloMeses` o ambos; una regla única requiere
`odometroObjetivo`, `fechaObjetivo` o ambos. Los intervalos deben ser positivos
y las distancias/días de aviso deben ser cero o mayores.

La respuesta es **201 Created**. Guarda el `id` en `ruleId` con este script:

```javascript
const respuesta = pm.response.json();

if (respuesta.meta?.status === "SUCCESS" && respuesta.data?.id) {
  pm.environment.set("ruleId", respuesta.data.id);
}
```

### Consultar reglas

- **Todas las reglas propias:** `GET {{baseUrl}}/api/reglas-mantenimiento`
- **Filtrar por vehículo propio:** `GET {{baseUrl}}/api/reglas-mantenimiento?vehiculoId={{vehicleId}}`
- **Obtener una regla:** `GET {{baseUrl}}/api/reglas-mantenimiento/{{ruleId}}`

Las respuestas son **200 OK**. El filtro por vehículo solo acepta vehículos
propios. Un ID inexistente o perteneciente a otro usuario responde
**404 Not Found**.

### Actualizar o eliminar una regla

- **Actualizar:** `PUT {{baseUrl}}/api/reglas-mantenimiento/{{ruleId}}`
- **Eliminar:** `DELETE {{baseUrl}}/api/reglas-mantenimiento/{{ruleId}}`

Ambas rutas requieren Bearer token. Para actualizar, envía el objeto completo
usado al crear. La respuesta es **200 OK** al actualizar y **204 No Content**
al eliminar. Solo se puede modificar o eliminar una regla asociada a un
vehículo propio.

## Errores principales

Los errores usan el formato `ApiResponse` con el detalle en `error`.

| HTTP | Código | Significado |
| --- | --- | --- |
| `400 Bad Request` | `VALIDATION_ERROR` | Campos faltantes o fuera de rango. |
| `400 Bad Request` | `MAINTENANCE_RULE_INTERVAL_REQUIRED` | Regla recurrente sin intervalo. |
| `400 Bad Request` | `MAINTENANCE_RULE_TARGET_REQUIRED` | Regla única sin objetivo. |
| `401 Unauthorized` | `AUTHENTICATION_REQUIRED` | Falta un token válido. |
| `404 Not Found` | `VEHICLE_NOT_FOUND` | Vehículo inexistente o ajeno. |
| `404 Not Found` | `ODOMETER_READING_NOT_FOUND` | Lectura inexistente o ajena. |
| `404 Not Found` | `MAINTENANCE_RULE_NOT_FOUND` | Regla inexistente o ajena. |
| `404 Not Found` | `MAINTENANCE_CATEGORY_NOT_FOUND` | Categoría inexistente. |
| `409 Conflict` | `MAINTENANCE_CATEGORY_ALREADY_EXISTS` | Ya existe una categoría con ese nombre. |
| `409 Conflict` | `MAINTENANCE_CATEGORY_IN_USE` | La categoría está asociada a una regla o servicio. |
