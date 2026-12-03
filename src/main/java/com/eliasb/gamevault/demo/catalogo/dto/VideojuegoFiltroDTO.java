package com.eliasb.gamevault.demo.catalogo.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

public record VideojuegoFiltroDTO(
            String titulo,
            BigDecimal precioMin,
            BigDecimal precioMax,
            Long estudioId,
            String plataforma,
            String idAppSwitch,
            LocalDate fechaDesde
    ) {}

// El nombre del campo es el nombre del parámetro que irá en la URL (?fechaDesde=...).

