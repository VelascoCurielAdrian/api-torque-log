# REQ: control de usuarios del taller

## Objetivo

Permitir que los administradores de un taller gestionen las cuentas de sus
usuarios durante todo su ciclo de vida: alta, edición, desactivación y
reactivación, siguiendo el mismo flujo de trabajo que los módulos de clientes y
vehículos.

## Alcance

| Operación | Ruta | Respuesta |
| --- | --- | --- |
| Listar | `GET /api/usuarios` | 200 |
| Obtener | `GET /api/usuarios/{id}` | 200 / 404 |
| Dar de alta | `POST /api/usuarios` | 201 / 409 |
| Editar | `PUT /api/usuarios/{id}` | 200 / 404 / 409 |
| Desactivar | `PATCH /api/usuarios/{id}/desactivar` | 200 / 409 |
| Reactivar | `PATCH /api/usuarios/{id}/activar` | 200 |

Fuera de alcance: cambio de contraseña por parte del administrador y borrado
físico de usuarios.

## Reglas de negocio

1. **Autorización por rol.** Solo `ADMIN` y `SUPER_ADMIN` pueden usar las rutas.
   El rol se consulta en la base de datos en cada petición, no se toma del token.
2. **Solo `SUPER_ADMIN` asigna `SUPER_ADMIN`.** Un `ADMIN` que intente crear o
   editar a un usuario con ese rol recibe 403 (`USER_FORBIDDEN`).
3. **Aislamiento por taller.** Todas las operaciones se acotan al taller del
   usuario autenticado. Un ID de otro taller responde 404 (`USER_NOT_FOUND`).
4. **Correo único.** Se normaliza a minúsculas. Un correo repetido responde 409
   (`AUTH_EMAIL_ALREADY_REGISTERED`).
5. **Desactivación lógica.** Desactivar marca `activo = false`; nunca borra la fila,
   para conservar la auditoría.
6. **Auto-desactivación prohibida.** Un usuario no puede desactivar su propia
   cuenta (409, `USER_SELF_DEACTIVATION`).
7. **Login bloqueado.** Una cuenta inactiva no puede iniciar sesión. La respuesta
   es la misma que con credenciales incorrectas (`AUTH_INVALID_CREDENTIALS`), para
   no revelar que la cuenta existe.
8. **Sesión revocada.** Un usuario desactivado no puede operar con un token vigente
   en ninguna ruta de negocio (`TallerSesion` lo rechaza con 401).
9. **Contraseñas.** Se cifran con BCrypt y nunca se devuelven.

## Criterios de aceptación

- Un `ADMIN` da de alta un usuario y el listado del taller lo incluye.
- Un usuario sin rol administrativo recibe 403 en todas las rutas.
- Un `ADMIN` no puede crear un `SUPER_ADMIN`; un `SUPER_ADMIN` sí puede.
- Un ID de otro taller responde 404.
- Después de desactivar, la cuenta no inicia sesión y su token no accede a
  `/api/clientes`.
- Al reactivar, la cuenta vuelve a iniciar sesión.
- No se puede desactivar la propia cuenta.

## Limitaciones conocidas

- Un `ADMIN` puede desactivar a otro `ADMIN` del mismo taller. Si esto no debe
  permitirse, se requiere una nueva regla.
- Con solo dos roles, siempre existe al menos un administrador activo mientras
  el actor sea activo, por lo que no se implementó una regla de "último
  administrador".
- Las pruebas usan H2 con el perfil `test`; no se validó contra PostgreSQL.

## Archivos

- `controllers/usuario/UsuarioController.java`
- `services/usuario/UsuarioService.java`, `UsuarioServiceImpl.java`
- `services/taller/TallerSesion.java` (rechaza cuentas inactivas)
- `services/auth/AuthServiceImpl.java` (login solo con cuentas activas)
- `dto/usuario/UsuarioAltaRequest.java`, `UsuarioActualizarRequest.java`, `UsuarioResponse.java`
- `exceptions/UsuarioNoEncontradoException.java`, `UsuarioNoAutorizadoException.java`
- `repositories/UsuarioRepository.java`
- `src/test/java/com/dev/apitorquelog/controllers/usuario/UsuarioIntegrationTests.java`
- `docs/guia-postman-usuarios.md`
