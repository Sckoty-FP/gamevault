# Excepciones (GlobalExceptionHandler)

Cuando algo falla, la respuesta sale siempre con el mismo formato (`ErrorResponse`) y no con el error feo de Spring.

## Handler nuevo (receta)
1. Miro qué excepción salta (el log, o un 500 al probar con curl).
2. Copio un handler parecido. El 8 es el más corto.
3. Cambio: la clase en `@ExceptionHandler`, el tipo de `ex`, el código, el título y el mensaje.
4. Pruebo con curl que ya no sale 500.

## Marcas en el código
- [8.1] `@RestControllerAdvice`: esta clase vigila todos los controllers
- [8.2] `@ExceptionHandler(X.class)`: este método coge la excepción X
- [8.3] `new ErrorResponse(...)`: fecha, código, título, mensaje y ruta
- [8.4] `ResponseEntity.status(...).body(...)`: el código HTTP que sale de verdad
- [8.5] `fields`: solo en el 1, para los errores de cada campo del @Valid
- [8.6] `Exception.class`: la red de seguridad, coge todo lo demás

## Qué handler coge qué
| Handler | Cuándo | Código |
|---|---|---|
| 1 | un DTO con @Valid no cumple | 400 (con `fields`) |
| 2 | `ResponseStatusException` (los 404 del service) | el que lleve |
| 3 | sort inválido en la paginación | 400 |
| 4 | la base de datos dice que no (FK, duplicado) | 409 |
| 5 | cualquier otra | 500 |
| 6 | login con credenciales malas | 401 |
| 7 | ruta que no existe | 404 |
| 8 | id con letras (`/videojuegos/abc`) | 400 |

Spring elige el handler más específico. `Exception.class` va de último recurso.

## El 401 y el 403 de seguridad
No pasan por el GlobalExceptionHandler. Los hacen `ErrorResponseAuthenticationEntryPoint` (401, sin token) y `ErrorResponseAccessDeniedHandler` (403, sin el rol), porque el error salta antes de llegar al controller. Usan el mismo `ErrorResponse`.

## Cosas que me han fallado
- El import de `AuthenticationException` tiene que ser `org.springframework.security.core`, no `javax.naming`. Con el otro no lo coge y el login mal da 500.
