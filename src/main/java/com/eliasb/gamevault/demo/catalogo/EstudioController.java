package com.eliasb.gamevault.demo.catalogo;

import com.eliasb.gamevault.demo.catalogo.dto.EstudioCreateDTO;
import com.eliasb.gamevault.demo.catalogo.dto.EstudioRankingConPosicionDTO;
import com.eliasb.gamevault.demo.catalogo.dto.EstudioRankingDTO;
import com.eliasb.gamevault.demo.catalogo.dto.EstudioResponseDTO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController                                        // [5.1] devuelve JSON
@RequestMapping("/api/v1/estudios")                 // [5.1] ruta base
@RequiredArgsConstructor                              // [5.1]
public class EstudioController {
    private final EstudioService estudioService;      // [5.2] inyección

    @Operation(summary = "Listar todos los estudios")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Lista de estudios (puede estar vacía)")
    })
    @GetMapping                                    // [5.3] lista   GET devuelve List con service.findAll()
    public ResponseEntity<List<EstudioResponseDTO>>
    getAll() {
        return ResponseEntity.ok(
                estudioService.findAll());
    }
    @Operation(summary = "Obtener un estudio por su id")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Estudio encontrado"),
            @ApiResponse(responseCode = "404", description = "No existe ningún estudio con ese id")
    })
    @GetMapping("/{id}")                                    // [5.4] por id, 404 si no existe
    public ResponseEntity<EstudioResponseDTO> getById(@PathVariable Long id) {
        return ResponseEntity.ok(estudioService.findById(id));
    }
    @Operation(summary = "Crear un estudio nuevo")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Estudio creado correctamente"),
            @ApiResponse(responseCode = "400", description = "El cuerpo de la petición no supera las validaciones")
    })
    @PostMapping                                        // [5.5] crear, devuelve 201
    public ResponseEntity<EstudioResponseDTO> create(
            @Valid @RequestBody EstudioCreateDTO dto) {
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(estudioService.create(dto));
    }
    @Operation(summary = "Actualizar un estudio existente")              // [5.8] Swagger: documenta cada endpoint
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Estudio actualizado correctamente"),
            @ApiResponse(responseCode = "400", description = "El cuerpo de la petición no supera las validaciones"),
            @ApiResponse(responseCode = "404", description = "No existe ningún estudio con ese id")
    })
    @PutMapping("/{id}")                             // [5.6] actualizar, devuelve 200 necesita ID de lo que actualizara
    public ResponseEntity<EstudioResponseDTO> update(
            @PathVariable Long id,
            @Valid @RequestBody EstudioCreateDTO dto) {
        return ResponseEntity.ok(
                estudioService.update(id, dto));
    }
    @Operation(summary = "Borrar un estudio")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Estudio borrado correctamente"),
            @ApiResponse(responseCode = "404", description = "No existe ningún estudio con ese id")
    })
    @DeleteMapping("/{id}")                             // [5.7] borrar, devuelve 204 sin cuerpo Necesita ID.
    public ResponseEntity<Void> delete(
            @PathVariable Long id) {
        estudioService.delete(id);
        return ResponseEntity.noContent().build();
    }
    @Operation(summary = "Ranking de estudios por número de videojuegos publicados")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Ranking completo, ordenado de más a menos videojuegos")
    })
    @GetMapping("/ranking")
    public ResponseEntity<List<EstudioRankingDTO>> getRanking() {
        return ResponseEntity.ok(estudioService.obtenerRanking());
    }
    @Operation(summary = "Ranking de estudios con su posición numérica")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Ranking completo, con la posición de cada estudio ya calculada")
    })
    @GetMapping("/ranking-con-posicion")                               // [5.9] endpoint extra: llama a una consulta del service
    public ResponseEntity<List<EstudioRankingConPosicionDTO>> getRankingConPosicion() {
        return ResponseEntity.ok(estudioService.obtenerRankingConPosicion());
    }
}
