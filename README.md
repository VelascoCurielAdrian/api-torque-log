# API Torque Log

## Estructura

El paquete base es `com.dev.apitorquelog` y separa el código por responsabilidad:

- `config`: configuración de Spring y auditoría JPA.
- `controllers`: endpoints REST; se agregan al implementar el CRUD.
- `dto`: contratos de entrada y salida, agrupados por recurso y validados.
- `entities`: entidades JPA, enums y clases base de auditoría.
- `exceptions`: excepciones de dominio y manejo centralizado de errores.
- `infrastructure`: integraciones y adaptadores externos.
- `mappers`: conversión entre entidades y DTOs.
- `repositories`: acceso a datos con Spring Data JPA.
- `services`: casos de uso y reglas de negocio.

Las entidades reflejan las tablas de `negocio.sql`. Las relaciones usan carga
perezosa y los DTOs exponen identificadores en lugar de serializar entidades.
Las entidades usan Lombok `@Getter` y `@Setter`; los IDs generados y los campos
calculados permanecen sin setter. Se evita `@Data` para no incluir relaciones
JPA en `toString`, `equals` o `hashCode`.
`AuthService` ofrece registro e inicio de sesión; codifica contraseñas con
BCrypt y nunca devuelve el hash. Los tokens JWT son stateless y las rutas
protegidas requieren `Authorization: Bearer <token>`. `AuthController` expone
registro e inicio de sesión con respuestas envueltas en `ApiResponse`; los
errores de dominio, validación y seguridad usan el formato compartido.

## Persistencia local

Spring carga las variables de `.env` desde la raíz del proyecto. Copia
`.env.example` a `.env` y configura `DB_URL`, `DB_USERNAME` y `DB_PASSWORD`.
El `.env` real está excluido de Git; no agregues credenciales ni claves reales
al archivo de ejemplo.
La aplicación escucha en el puerto indicado por `SERVER_PORT` (8094 por
defecto); puedes cambiarlo en `.env` o mediante una variable de entorno.

El esquema de PostgreSQL debe existir y coincidir con `negocio.sql`, ya que
Hibernate lo valida al iniciar sin modificarlo.

Configura `JWT_SECRET` como una clave Base64 de al menos 256 bits; genera una
con `openssl rand -base64 32`. `JWT_ACCESS_TOKEN_TTL` acepta una duración
ISO-8601 y su valor predeterminado es `PT15M`. El valor del archivo de ejemplo
es solo para desarrollo local.

Las pruebas usan una base H2 aislada mediante el perfil `test`.

## Docker

Docker ejecuta únicamente PostgreSQL para desarrollo local; Spring Boot se
ejecuta directamente con Maven:

```bash
docker compose up -d
./mvnw spring-boot:run
```

Compose expone PostgreSQL en `localhost:5432`, crea la base `torque_log` y
ejecuta `negocio.sql` al crear por primera vez el volumen. Las credenciales
predeterminadas coinciden con `.env.example`. Para modificarlas, crea un
archivo `.env` basado en `.env.example`.

Para reiniciar desde un esquema limpio:

```bash
docker compose down -v
docker compose up -d
```
