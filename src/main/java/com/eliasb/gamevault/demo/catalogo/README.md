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

## Filtros

### Añadir un filtro que ya tiene su Specification (3 pasos)
1. `VideojuegoFiltroDTO`: campo nuevo al final. El nombre es el parámetro de la URL.
2. `VideojuegoSpecifications`: método nuevo, copiando el que más se parezca.
3. `VideojuegoService`, en `findAllPaginated`: una línea `.and(...)`. El `;` 

Specification que copio (`lanzadoDesde`):
```java
public static Specification<Videojuego> lanzadoDesde(LocalDate fechaDesde) {   // 1
    if (fechaDesde == null) {                                                  // 2
        return Specification.unrestricted();                                   // igual
    }
    return (root, query, criteriaBuilder) ->                                   // igual
            criteriaBuilder.greaterThanOrEqualTo(                              // 3
                    root.get("fechaLanzamiento"),                              // 4
                    fechaDesde);                                               // 2
}
```
Qué cambio:
1. Nombre del método y tipo del parámetro.
2. Nombre del parámetro (en el `if` y al final).
3. La comparación (`equal`, `like`, `greaterThanOrEqualTo`, `lessThanOrEqualTo`).
4. El campo, con el nombre de la entidad (`fechaLanzamiento`, no `fecha_lanzamiento`).

Cuál copio: texto -> `tituloContiene`, mínimo -> `precioMayorOIgualA`, máximo -> `precioMenorOIgualA`, id -> `perteneceAlEstudio`, JSONB -> `conIdAppSwitch`.
El tipo tiene que ser el mismo en el DTO, en la Specification y en la entidad.

Línea del service: `.and(VideojuegoSpecifications.lanzadoDesde(filtro.fechaDesde()))`
(nombre del método de la Specification y campo del DTO de filtro).

Prueba: `curl -s "http://localhost:8080/api/v1/videojuegos?fechaDesde=2020-01-01"`

### Filtro completo desde cero, en un recurso que no tiene (5 pasos)
1. Clase `XxxSpecifications`, copiando la estructura de `VideojuegoSpecifications`.
2. `XxxRepository`: que extienda también `JpaSpecificationExecutor<Xxx>`.
3. `XxxFiltroDTO`: un record con los campos del filtro.
4. `XxxService`: método que arma el `Specification` con los `.and(...)` y llama a `findAll(spec, pageable)`.
5. `XxxController`: el `getAll` recibe `@ParameterObject` el filtro y `@PageableDefault` el `Pageable`, y devuelve una `Page`.


## Campo nuevo (cualquier campo)
Empiezo siempre por la entidad. El repository y el controller no cambian.
1. `Videojuego` (entidad): el campo con sus anotaciones. Lombok ya le crea el getter y el setter.
2. `VideojuegoCreateDTO`: el campo, con su validación si la lleva (`@NotBlank`, `@Size`...). Sin validación = opcional.
3. `VideojuegoResponseDTO`: el campo al final del record.
4. `VideojuegoService`, `mapToDTO`: lo añado en el mismo orden que el DTO de respuesta.
5. `VideojuegoService`, `create` y `update`: un `videojuego.setX(dto.x());` en cada uno. El del `update` es el que se me olvida.

Si el campo es JSONB, la entidad lleva las dos anotaciones juntas:
`@JdbcTypeCode(SqlTypes.JSON)` y `@Column(columnDefinition = "jsonb")`, con tipo `Map<String, Object>`.

Compruebo con un POST y un PUT en Swagger que el campo se guarda y vuelve en la respuesta.