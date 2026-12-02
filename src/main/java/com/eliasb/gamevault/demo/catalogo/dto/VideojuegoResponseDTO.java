package com.eliasb.gamevault.demo.catalogo.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Map;

public record VideojuegoResponseDTO(                // [3.4] lo que devuelve la API
        Long id,
        String titulo,
        BigDecimal precio,
        LocalDate fechaLanzamiento,
        String nombreEstudio,                            // [3.4] dato simple, no la entidad Estudi

        Map<String, Object>detallesPlataforma
) {
}
