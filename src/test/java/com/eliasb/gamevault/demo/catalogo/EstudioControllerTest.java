package com.eliasb.gamevault.demo.catalogo;

import com.eliasb.gamevault.demo.catalogo.dto.EstudioResponseDTO;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(EstudioController.class)           // [7.1] arranca solo la parte web de este controller
@AutoConfigureMockMvc(addFilters = false)         // [7.2] sin seguridad (los filtros apagados)
public class EstudioControllerTest {

    @Autowired
    private MockMvc mockMvc;                  // [7.3] simula las peticiones

    @MockitoBean
    private EstudioService estudioService;             // [7.4] service falso, no toca la base de datos


    @Test
    void getAll_DebeDevolverListaEstudios() throws Exception {
        var dto = new EstudioResponseDTO(1L, "SckotyGames", "España");
        when(estudioService.findAll()).thenReturn(List.of(dto));                             // [7.5] lo que devuelve el service falso

        mockMvc.perform(get("/api/v1/estudios"))                                      // [7.6] hago la petición
                .andExpect(status().isOk())                                                        // [7.7] espero 200
                .andExpect(jsonPath("$[0].nombre").value("SckotyGames"));        // [7.7] el primero de la lista
    }                                       // Sin conten. es una LISTA.
                // en los ID colocar "L" de Long.
    @Test
    void getById_DebeDevolver404_CuandoNoExiste() throws Exception {
        when(estudioService.findById(999L))                                                    // [7.5] el service falso lanza un 404
                .thenThrow(new ResponseStatusException(HttpStatus.NOT_FOUND, "Estudio no encontrado"));

        mockMvc.perform(get("/api/v1/estudios/999"))                               // [7.6]
                .andExpect(status().isNotFound());                                               // [7.7] espero 404
    }

    @Test
    void create_DebeDevolver201() throws Exception {
        var respuesta = new EstudioResponseDTO(1L, "SckotyGames", "España");
        when(estudioService.create(any())).thenReturn(respuesta);                              // [7.5] any(): me da igual el DTO que llegue
        String json = """
            {
              "nombre": "SckotyGames",
              "pais": "España"
            }
            """;                                                                            // cuerpo que mando
        mockMvc.perform(post("/api/v1/estudios")                                  // [7.6] POST con cuerpo
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isCreated());                                           // [7.7] espero 201
    }

    @Test
    void create_DebeDevolver400_CuandoNombreVacio () throws  Exception {
        String json = """
        { "nombre": "", "pais": "España" }
        """;
        mockMvc.perform(post("/api/v1/estudios").contentType(MediaType.APPLICATION_JSON).content(json))
                .andExpect(status().isBadRequest());
    }

    @Test
    void update_DebeDevolver200() throws Exception {
        var respuesta = new EstudioResponseDTO(1L,"SckotyGames", "España" );      // [7.6] PUT con id en la ruta
        when(estudioService.update(eq(1L), any())).thenReturn(respuesta);
        String json = """
            {
              "nombre": "SckotyGames",
              "pais": "España"
            }
            """;
        mockMvc.perform(put("/api/v1/estudios/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isOk());                                              // [7.7] espero 200
    }

    @Test
    void update_DebeDevolver404_NoEncuentra() throws Exception { 
        when(estudioService.update(eq(999L), any()))
        .thenThrow(new ResponseStatusException(HttpStatus.NOT_FOUND, "Videojuego no encontrado"));
        String json = """
        {
          "nombre": "SckotyGames",
          "pais": "España"
        }
        """;
        mockMvc.perform(put("/api/v1/estudios/999")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isNotFound());
    }


    @Test
    void delete_DebeDevolver204() throws Exception {                              // sin when(): el service falso no hace nada
        mockMvc.perform(delete("/api/v1/estudios/1"))                  // [7.6]
                .andExpect(status().isNoContent());                             // [7.7] espero 204

    }
}
