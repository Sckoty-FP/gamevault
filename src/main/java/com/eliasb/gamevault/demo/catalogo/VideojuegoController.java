package com.eliasb.gamevault.demo.catalogo;

import com.eliasb.gamevault.demo.catalogo.dto.VideojuegoCreateDTO;
import com.eliasb.gamevault.demo.catalogo.dto.VideojuegoFiltroDTO;
import com.eliasb.gamevault.demo.catalogo.dto.VideojuegoResponseDTO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Page;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.data.domain.Pageable;
import java.util.List;
import java.util.Map;

@RestController                                   // Clase recibe peticiones y serializa respuestas HTTP
@RequestMapping("/api/v1/videojuegos")         // RUTA metodos del controlador     // ruta base de la clase
@RequiredArgsConstructor                          // [5.1] Lombok crea el constructor
public class VideojuegoController {
    private final VideojuegoService videojuegoService;      // [5.2] inyección del service

    @GetMapping("/{id}")      // [5.4] GET /api/v1/videojuegos/{id}          //Verbo GET + ruta variable
    public ResponseEntity<VideojuegoResponseDTO> getById(@PathVariable Long id) {
        return ResponseEntity.ok(videojuegoService.findById(id));
    }


    @Operation(summary = "Crear un videojuego nuevo")                          // [5.8] Swagger: solo documentación
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Videojuego creado correctamente"),
            @ApiResponse(responseCode = "400", description = "El cuerpo de la petición no supera las validaciones"),
            @ApiResponse(responseCode = "404", description = "El estudio indicado no existe")
    })
    @PostMapping                                                // [5.5] crear, devuelve 201
    public ResponseEntity<VideojuegoResponseDTO> create(
        @Valid @RequestBody VideojuegoCreateDTO dto) {                  // @Valid activa las validaciones del DTO
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(videojuegoService.create(dto));
    }


    @Operation(summary = "Actualizar un videojuego existente")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Videojuego actualizado correctamente"),
            @ApiResponse(responseCode = "400", description = "El cuerpo de la petición no supera las validaciones"),
            @ApiResponse(responseCode = "404", description = "No existe ningún videojuego con ese id, o el estudio indicado no existe")
    })
    @PutMapping("/{id}")
    public ResponseEntity<VideojuegoResponseDTO> update(                 // [5.6] actualizar, devuelve 200
            @PathVariable Long id,                                      // id de la ruta
            @Valid @RequestBody VideojuegoCreateDTO dto) {              // @Valid activa las validaciones del DTO
        return ResponseEntity.ok(
                videojuegoService.update(id, dto));
    }


    @Operation(summary = "Borrar un videojuego")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Videojuego borrado correctamente"),
            @ApiResponse(responseCode = "404", description = "No existe ningún videojuego con ese id")
    })
    @DeleteMapping("/{id}")                                               // [5.7] borrar, devuelve 204 sin cuerpo
    public ResponseEntity<Void> delete(
            @PathVariable Long id) {
        videojuegoService.delete(id);
        return ResponseEntity.noContent().build();
    }

    @Operation(summary = "Listar videojuegos, con filtros opcionales y paginación")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Página de videojuegos que cumplen los filtros indicados (puede estar vacía)")
    })
    @GetMapping                                                  // [5.3] lista con filtros y paginación: devuelve Page
    public ResponseEntity<Page<VideojuegoResponseDTO>> getAll(
            @ParameterObject @ModelAttribute VideojuegoFiltroDTO filtro,              // filtros opcionales del ?
            @ParameterObject @PageableDefault(size = 5) Pageable pageable               // página y orden; por defecto 5
    ) {
        return ResponseEntity.ok(videojuegoService.findAllPaginated(filtro, pageable));
    }


    @Operation(summary = "Listar los videojuegos publicados por un estudio, buscando por su nombre exacto")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Videojuegos del estudio indicado (vacía si no tiene ninguno, o si el nombre no existe)")
    })
    @GetMapping("/por-nombre-de-estudio/{nombre}")                             // [5.9] extra: usa JPQL del repository
    public ResponseEntity<List<VideojuegoResponseDTO>> getPorEstudio(@PathVariable String nombre) {
        return ResponseEntity.ok(videojuegoService.buscarPorEstudio(nombre));
    }


    @Operation(summary = "Aplicar un descuento del 10% a todos los videojuegos de un estudio")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Descuento aplicado; el cuerpo indica cuántos videojuegos se han visto afectados")
    })
    @PostMapping("/descuento/{estudioId}")                                                    // [5.9] extra: modifica datos, devuelve 200
    public ResponseEntity<Map<String, Integer>> aplicarDescuento(@PathVariable Long estudioId) {
        int actualizados = videojuegoService.aplicarDescuento(estudioId);
        return ResponseEntity.ok(Map.of("videojuegosActualizados", actualizados));
    }


    @Operation(summary = "Filtrar videojuegos por plataforma, con SQL nativo (jsonb_exists)")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Videojuegos que tienen esa plataforma en detallesPlataforma")
    })
    @GetMapping("/por-plataforma-nativa")                                                      // [5.9] extra: consulta nativa
    public ResponseEntity<List<VideojuegoResponseDTO>> getPorPlataformaNativa(@RequestParam String plataforma) {
        return ResponseEntity.ok(videojuegoService.buscarPorPlataformaNativo(plataforma));
    }

    
    @Operation(summary = "Filtrar videojuegos por idApp de Switch, con SQL nativo (ruta anidada)")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Videojuegos cuyo detallesPlataforma.switch.idApp coincide exactamente")
    })
    @GetMapping("/por-idapp-switch-nativo")                                                // [5.9] extra: consulta nativa, ruta JSON anidada
    public ResponseEntity<List<VideojuegoResponseDTO>> getPorIdAppSwitchNativo(@RequestParam String idApp) {
        return ResponseEntity.ok(videojuegoService.buscarPorIdAppSwitchNativo(idApp));
    }
}
