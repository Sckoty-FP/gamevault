# Tests

Aquí anoto cómo hacer un test cuando me lo pidan. 

## Test del controller (con mock)
1. @WebMvcTest(MiController.class): arranca solo la parte web, sin base de datos
2. @AutoConfigureMockMvc(addFilters = false): sin seguridad
3. @Autowired MockMvc: lo que simula las peticiones
4. @MockitoBean del service: un service falso
5. Preparar lo que devuelve el service falso:
   - que devuelva algo: when(service.metodo(...)).thenReturn(dto)
   - que dé un 404: when(service.metodo(...)).thenThrow(new ResponseStatusException(HttpStatus.NOT_FOUND, "..."))
6. Hacer la petición: mockMvc.perform(get("/ruta")). Si lleva cuerpo: .contentType(MediaType.APPLICATION_JSON).content(json)
7. Comprobar: .andExpect(status().isOk()) y .andExpect(jsonPath("$.campo").value(...))

Ojo: si en el when uso any() en un argumento, los demás también llevan matcher, por ejemplo eq(1L).
El test de borrar no lleva when(), porque el service falso no hace nada.

## Los que ya tengo
En los dos controllers: lista (200), id que no existe (404), crear (201), actualizar (200) y borrar (204).

## Los que me pueden pedir nuevos
Error 400 por validación. Aquí no hace falta when(), porque @Valid lo rechaza antes de llegar al service:

    String json = """
        { "nombre": "", "pais": "España" }
        """;
    mockMvc.perform(post("/api/v1/estudios").contentType(MediaType.APPLICATION_JSON).content(json))
            .andExpect(status().isBadRequest());

Actualizar un id que no existe (404):

    when(estudioService.update(eq(999L), any()))
            .thenThrow(new ResponseStatusException(HttpStatus.NOT_FOUND, "Estudio no encontrado"));
    mockMvc.perform(put("/api/v1/estudios/999").contentType(MediaType.APPLICATION_JSON).content(json))
            .andExpect(status().isNotFound());

Lista vacía:

    when(estudioService.findAll()).thenReturn(List.of());
    mockMvc.perform(get("/api/v1/estudios"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.length()").value(0));

Mirar el JSON del error:

    .andExpect(jsonPath("$.status").value(404))

## Por si me preguntan
- Con el mock no se prueba la base de datos ni la seguridad. Solo que el controller recibe la petición, llama al service y responde con el código correcto.
- @MockitoBean es un service falso: no toca la base de datos y devuelve lo que yo le digo.
- jsonPath mira dentro del JSON de la respuesta. $.nombre es un campo, $[0].nombre es el primero de una lista y $.content[0] es el primero de una página.


## Test de integración (copiar y cambiar)
Está en VideojuegoApiIntegrationTest. Arranca la aplicación entera con un PostgreSQL de verdad (Testcontainers) y hace peticiones reales con login. Un test nuevo sale copiando uno que ya está y cambiando cuatro cosas: el método, el cuerpo, el token y lo que espero.

Ya tengo hechas dos ayudas que reutilizo:
- loginComoAdmin(): devuelve el token del admin
- crearEstudio(token, "nombre"): crea un estudio y devuelve su id. El nombre tiene que ser distinto en cada test

Plantilla:

    @Test
    void nombre_DebeDevolverXXX_CuandoYYY() throws Exception {
        String adminToken = loginComoAdmin();
        Long estudioId = crearEstudio(adminToken, "Estudio de mi test");

        mockMvc.perform(put("/api/v1/videojuegos/999999")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                { "titulo": "X", "precio": 10.0, "fechaLanzamiento": "2022-03-15", "estudioId": %d }
                                """.formatted(estudioId)))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));
    }

Si el test necesita un videojuego que ya exista, primero lo creo con un POST a /api/v1/videojuegos y saco su id así:

    Long videojuegoId = Long.parseLong(JsonPath.read(respuesta, "$.id").toString());

## Qué cambio según el caso
- 404 porque el id no existe: PUT, GET o DELETE a /api/v1/videojuegos/999999 con el token de admin y espero isNotFound()
- 400 por validación: creo el videojuego antes y hago PUT con un campo mal (precio -5) sobre su id. Espero isBadRequest()
- 403 por rol: registro un usuario normal (POST /api/v1/auth/register, espero isCreated()), hago login con él, saco su token y hago el PUT con ese token. Espero isForbidden()
- 401 sin login: la misma petición sin la cabecera Authorization. Espero isUnauthorized()
- 201 al crear: POST con un cuerpo válido y espero isCreated()
- Filtro: creo un videojuego con detallesPlataforma y hago GET a /api/v1/videojuegos?plataforma=steam. Miro con jsonPath que salga o que no salga

## Cosas que me han fallado
- Si un username o un nombre de estudio se repite entre tests, falla. Pongo uno distinto en cada test.
- Si me da 403 siendo admin en una ruta nueva, falta la regla en SecurityConfig, o el PUT y el DELETE no llevan /** al final.
- Si no arranca, miro que Docker esté abierto.
- Para ejecutar solo esta clase: ./mvnw -B -Dtest=VideojuegoApiIntegrationTest test
