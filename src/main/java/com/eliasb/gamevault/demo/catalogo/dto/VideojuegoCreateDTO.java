package com.eliasb.gamevault.demo.catalogo.dto;

import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.time.LocalDate;

public record VideojuegoCreateDTO(
        @NotBlank @Size(max = 150) String titulo,
        @NotNull @PositiveOrZero BigDecimal precio,
        @NotNull @PastOrPresent LocalDate fechaLanzamiento,
        @NotNull long estudioId) {

}
