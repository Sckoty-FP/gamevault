package com.eliasb.gamevault.demo.catalogo.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.*;


public record EstudioCreateDTO(                                                 // [3.2] lo que envía el cliente
        @NotBlank(message = "El nombre del estudio no puede estar vacío.")                  // [3.2] texto obligatorio
        @Size(max = 150, message = "El nombre no puede tener mas de 150 caracteres.")
        String nombre,
        @NotBlank(message = "El pais del estudio no puede estar vacío.")
        @Size(max = 150, message = "El pais no puede tener mas de 150 caracteres")
        String pais

) {
}
