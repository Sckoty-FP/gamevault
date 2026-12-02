package com.eliasb.gamevault.demo.catalogo.dto;

import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Map;

// [3-1] RECORD importante....
public record VideojuegoCreateDTO(                  // [3.2] lo que envía el cliente
        @NotBlank(message = "El título no puede estar vacío.")                        // [3.2] texto obligatorio
        @Size(max = 150, message = "El título no puede superar los 150 caracteres.")
        String titulo,

        @NotNull(message = "El precio no puede estr vacio.")                    // [3.2] número obligatorio
        @PositiveOrZero(message = "El precio no puede ser negativo")            // [3.2] 0 o más
        BigDecimal precio,

        @NotNull(message = "La fecha de lanzamiento no puede estar vacia")
        @PastOrPresent(message = "La fecha de lanzamiento no puede ser futura ")        // [3.2] fecha no futura
        LocalDate fechaLanzamiento,

        @NotNull(message = "El id del video juego debe ser obligatorio ")       // [3.3] solo el id del estudio
        @Positive(message = "El id del video juego debe ser positivo")
        Long estudioId,

        Map<String, Object>detallesPlataforma                         // [3.2] opcional, sin validación
) {}


