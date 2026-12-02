# Catalogo: si me piden un recurso nuevo

Se hace siempre en este orden. Los números son las marcas [N.x] del código.

1. Entidad
   Crea la clase con @Entity, @Table, @Getter, @Setter, @Id y @GeneratedValue(IDENTITY), y sus atributos.
   Relación: el lado "muchos" (el que tiene la FK) lleva @ManyToOne(fetch = LAZY) y @JoinColumn. El lado "uno" lleva @OneToMany(mappedBy = ...) y la lista con new ArrayList<>().
   Si lleva JSON: @JdbcTypeCode(SqlTypes.JSON) y @Column(columnDefinition = "jsonb").

2. Repository
   interface que extiende JpaRepository<Entidad, Long>. Ya trae lo básico.
   Consulta propia: @Query. Si cambia datos (UPDATE o DELETE), también @Modifying y @Transactional.

3. DTOs (public record)
   CreateDTO: lo que manda el cliente, con validaciones (@NotBlank, @NotNull, @Size...). Con relación: solo el id del otro lado.
   ResponseDTO: lo que devuelve la API, con id.

4. Service
   @Service y @RequiredArgsConstructor, con el repository como private final (y el del padre si hay FK).
   Cada método con @Transactional (readOnly = true si solo lee).
   Si no existe: orElseThrow(() -> new ResponseStatusException(NOT_FOUND, "..."))
   Crear: new + set + save. Actualizar: findById + set + save. Borrar: existsById + deleteById.
   mapToDTO privado, de entidad a ResponseDTO.

5. Controller
   @RestController, @RequestMapping("/api/v1/recurso") y @RequiredArgsConstructor, con el service como private final.
   GET lista, GET /{id}, POST (devuelve 201), PUT /{id}, DELETE /{id} (devuelve 204).
   @Valid @RequestBody en POST y PUT. @PathVariable para el id.

6. Seguridad: mira el README de la carpeta seguridad.
7. Test: mira el README de la carpeta de tests.

## Si me piden otra cosa
- Campo nuevo: entidad, CreateDTO, ResponseDTO, mapToDTO y los set... de crear y actualizar.
- Filtro nuevo: método en VideojuegoSpecifications, campo en el FiltroDTO y un .and(...) en el service.
- Consulta nueva: repository, método en el service y endpoint en el controller.
