package com.eliasb.gamevault.demo.catalogo;

import com.eliasb.gamevault.demo.catalogo.dto.VideojuegoResponseDTO;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(VideojuegoController.class)
@AutoConfigureMockMvc(addFilters = false)
class VideojuegoControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private VideojuegoService videojuegoService;

    @Test
    void getAll_DebeDevolverVideojuegosPaginados() throws Exception {
        var dto = new VideojuegoResponseDTO(1L, "Hades", new BigDecimal("24.99"), LocalDate.of(2020, 9, 17), "Supergiant Games", Map.of());
        Page<VideojuegoResponseDTO> pagina = new PageImpl<>(List.of(dto));                // la lista va dentro de una página

        when(videojuegoService.findAllPaginated(any(), any())).thenReturn(pagina);             // [7.5] any() dos veces: el filtro y la página

        mockMvc.perform(get("/api/v1/videojuegos"))                                  // [7.6]
                .andExpect(status().isOk())                                                         // [7.7]
                .andExpect(jsonPath("$.content[0].titulo").value("Hades"));     // [7.7] en una página, la lista está en content
    }                                     //$.content por que es una PAGINA.

    @Test
    void getById_DebeDevolver404_CuandoNoExiste() throws Exception {
        when(videojuegoService.findById(999L))
                .thenThrow(new ResponseStatusException(HttpStatus.NOT_FOUND, "Videojuego no encontrado"));

        mockMvc.perform(get("/api/v1/videojuegos/999"))
                .andExpect(status().isNotFound());
    }

    @Test
    void create_DebeDevolver201() throws Exception {
        var respuesta = new VideojuegoResponseDTO(1L, "Hades", new BigDecimal(24.99), LocalDate.of(2020, 9, 17), "Supergiant Games", Map.of());
        when(videojuegoService.create(any())).thenReturn(respuesta);
        String json = """
            {
              "titulo": "Hades",
              "precio": 24.99,
              "fechaLanzamiento": "2020-09-17",
              "estudioId": 1
            }
            """;
        mockMvc.perform(post("/api/v1/videojuegos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isCreated());
    }
    @Test
    void update_DebeDevolver200() throws Exception {
        var respuesta = new VideojuegoResponseDTO(1L, "Hades", new BigDecimal("24.99"), LocalDate.of(2020, 9, 17), "Supergiant Games", Map.of());
        when(videojuegoService.update(eq(1L), any())).thenReturn(respuesta);
        String json = """
            {
              "titulo": "Hades",
              "precio": 24.99,
              "fechaLanzamiento": "2020-09-17",
              "estudioId": 1
            }
            """;
        mockMvc.perform(put("/api/v1/videojuegos/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isOk());
    }
    @Test
    void delete_DebeDevolver204() throws Exception {
       mockMvc.perform(delete("/api/v1/videojuegos/1"))
               .andExpect(status().isNoContent());

    }
}
