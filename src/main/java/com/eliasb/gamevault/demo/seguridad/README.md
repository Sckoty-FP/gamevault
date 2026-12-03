# Seguridad: si me piden esto, miro esto

Casi todo se hace en SecurityConfig, dentro de authorizeHttpRequests.

## Ruta nueva (recurso nuevo)
Añadir sus líneas ANTES de anyRequest().denyAll(). Si no, todas sus rutas darán 403, incluso para el admin.
- pública: .requestMatchers(HttpMethod.GET, "/api/v1/recurso", "/api/v1/recurso/**").permitAll()
- solo admin: .requestMatchers(HttpMethod.POST, "/api/v1/recurso").hasRole("ADMIN")
- PUT y DELETE: con "/api/v1/recurso/**", porque la ruta lleva el id

## Cambiar quién puede entrar
Se cambia lo último de la línea:
- .hasRole("ADMIN"): solo admin
- .hasAnyRole("ADMIN", "USER"): admin o usuario (sin escribir ROLE_)
- .authenticated(): cualquiera con login
- .permitAll(): sin login
- .denyAll(): nadie

## * y **
- *: un solo tramo de la ruta (/descuento/*)
- **: los tramos que sean, también ninguno (/videojuegos/**)

## Rol nuevo
- Paso 1. RolUsuario.java
- Añade MODERADOR al enum:
- Paso 2. UsuariosSeed.java
- Arriba, debajo del @Value del admin, añade:
- Paso 3. src/main/resources/application-dev-local.yml
- Debajo de admin:, al mismo nivel, añade:
- Paso 4. SecurityConfig.java
- Busca la regla que quieras darle al ROL:
1. Añadirlo al enum RolUsuario.
2. Usarlo en la regla: hasRole("MODERADOR").
3. Si hace falta un usuario con ese rol, crearlo en UsuariosSeed. El /register siempre crea USER.

## Otras cosas
- Duración del token: gamevault.jwt.expiration-minutes en application-dev.yml.
- Contraseña del admin y clave del token: application-dev-local.yml (no se sube a GitHub).
- Mensaje del 401: ErrorResponseAuthenticationEntryPoint. Mensaje del 403: ErrorResponseAccessDeniedHandler.
- Quién soy: GET /api/v1/auth/me (AuthController).

## Cómo funciona (una frase)
Login -> JwtService crea el token -> el cliente lo manda en cada petición -> el jwtDecoder lo verifica -> el converter saca los roles -> hasRole decide.


- 401: no sé quién eres. 403: sé quién eres, pero no tienes permiso.
- Quien se registra entra siempre como USER. El rol está escrito en el código, no viene del cliente, porque si no cualquiera se haría ADMIN.
- El admin lo crea UsuariosSeed al arrancar.
- Sin sesiones ni cookies (STATELESS), por eso no hace falta CSRF.
- Las contraseñas se guardan con hash, nunca en claro.

- ERROR NUEVO ROL: 2. Borrar la tabla y dejar que se cree de nuevo (más rápido si no te importan los datos).

docker exec -it devcontainer-postgres-1 psql -U gamevault_user -d gamevault_db -c "DROP TABLE usuarios;"