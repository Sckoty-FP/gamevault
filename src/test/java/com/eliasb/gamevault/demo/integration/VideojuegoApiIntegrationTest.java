package com.eliasb.gamevault.demo.integration;

import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.testcontainers.postgresql.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Testcontainers
class VideojuegoApiIntegrationTest {

    @Container
    @ServiceConnection
    static final PostgreSQLContainer postgres = new PostgreSQLContainer("postgres:18-alpine");

    @Autowired
    private MockMvc mockMvc;

    private String loginComoAdmin() throws Exception {
        String respuesta = mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "username": "admin",
                                  "password": "admintest123"
                                }
                                """))
                .andExpect(status().isOk())
                .andReturn()
                .getResponse()
                .getContentAsString();

        return JsonPath.read(respuesta, "$.accessToken");
    }

    private Long crearEstudio(String adminToken, String nombre) throws Exception {
        String respuesta = mockMvc.perform(post("/api/v1/estudios")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "nombre": "%s",
                                  "pais": "Australia"
                                }
                                """.formatted(nombre)))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString();

        return Long.parseLong(JsonPath.read(respuesta, "$.id").toString());
    }

    @Test
    void filtrarPorPlataforma_DebeDevolverElVideojuego_CuandoLaTiene() throws Exception {
        String adminToken = loginComoAdmin();
        Long estudioId = crearEstudio(adminToken, "Estudio filtro Steam");

        mockMvc.perform(post("/api/v1/videojuegos")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                            {
                              "titulo": "Hades prueba Steam",
                              "precio": 24.99,
                              "fechaLanzamiento": "2020-09-17",
                              "estudioId": %d,
                              "detallesPlataforma": {"steam": {"idApp": 123}}
                            }
                            """.formatted(estudioId)))
                .andExpect(status().isCreated());

        mockMvc.perform(get("/api/v1/videojuegos")
                        .param("plataforma", "steam")
                        .param("titulo", "Hades prueba Steam"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].titulo").value("Hades prueba Steam"))
                .andExpect(jsonPath("$.content[0].detallesPlataforma.steam.idApp").value(123));
    }

    @Test
    void filtrarPorPlataforma_NoDebeDevolverElVideojuego_CuandoNoLaTiene() throws Exception {
        String adminToken = loginComoAdmin();
        Long estudioId = crearEstudio(adminToken, "Estudio filtro Xbox");

        mockMvc.perform(post("/api/v1/videojuegos")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                            {
                              "titulo": "Celeste prueba Xbox",
                              "precio": 19.99,
                              "fechaLanzamiento": "2018-01-25",
                              "estudioId": %d,
                              "detallesPlataforma": {"steam": {"idApp": 456}}
                            }
                            """.formatted(estudioId)))
                .andExpect(status().isCreated());

        mockMvc.perform(get("/api/v1/videojuegos")
                        .param("plataforma", "xbox")
                        .param("titulo", "Celeste prueba Xbox"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isEmpty());
    }

    @Test
    void crearVideojuego_DebeDevolver404_CuandoElEstudioNoExiste() throws Exception {
        String adminToken = loginComoAdmin();

        mockMvc.perform(post("/api/v1/videojuegos")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                            {
                              "titulo": "Juego fantasma",
                              "precio": 9.99,
                              "fechaLanzamiento": "2024-01-01",
                              "estudioId": 999999,
                              "detallesPlataforma": {"steam": {"idApp": 1}}
                            }
                            """))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));
    }

    @Test
    void actualizarVideojuego_DebeDevolver400_CuandoElPrecioEsNegativo() throws Exception {
        String adminToken = loginComoAdmin();
        Long estudioId = crearEstudio(adminToken, "Estudio precio negativo");

        String respuesta = mockMvc.perform(post("/api/v1/videojuegos")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                            {
                              "titulo": "Juego precio negativo",
                              "precio": 29.99,
                              "fechaLanzamiento": "2021-05-10",
                              "estudioId": %d,
                              "detallesPlataforma": {"steam": {"idApp": 789}}
                            }
                            """.formatted(estudioId)))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString();

        Long videojuegoId = Long.parseLong(JsonPath.read(respuesta, "$.id").toString());

        mockMvc.perform(put("/api/v1/videojuegos/" + videojuegoId)
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                            {
                              "titulo": "Juego precio negativo",
                              "precio": -5.00,
                              "fechaLanzamiento": "2021-05-10",
                              "estudioId": %d,
                              "detallesPlataforma": {"steam": {"idApp": 789}}
                            }
                            """.formatted(estudioId)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));
    }

    @Test
    void actualizarVideojuego_DebeDevolver404_CuandoElVideojuegoNoExiste() throws Exception {
        String adminToken = loginComoAdmin();
        Long estudioId = crearEstudio(adminToken, "Estudio videojuego inexistente");

        mockMvc.perform(put("/api/v1/videojuegos/999999")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                            {
                              "titulo": "Juego que no existe",
                              "precio": 19.99,
                              "fechaLanzamiento": "2022-03-15",
                              "estudioId": %d,
                              "detallesPlataforma": {"steam": {"idApp": 321}}
                            }
                            """.formatted(estudioId)))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));
    }

    @Test
    void actualizarVideojuego_DebeDevolver403_CuandoElUsuarioNoEsAdmin() throws Exception {
        String adminToken = loginComoAdmin();
        Long estudioId = crearEstudio(adminToken, "Estudio usuario sin permisos");

        String respuesta = mockMvc.perform(post("/api/v1/videojuegos")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                            {
                              "titulo": "Juego solo para admin",
                              "precio": 39.99,
                              "fechaLanzamiento": "2023-06-01",
                              "estudioId": %d,
                              "detallesPlataforma": {"steam": {"idApp": 654}}
                            }
                            """.formatted(estudioId)))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString();

        Long videojuegoId = Long.parseLong(JsonPath.read(respuesta, "$.id").toString());

        // Registrar un usuario normal (sin ADMIN). /register es permitAll(), no necesita token.
        mockMvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                            {
                              "username": "usuario403",
                              "password": "usuario403pass"
                            }
                            """))
                .andExpect(status().is2xxSuccessful());

        // Login con ese usuario para conseguir un token sin rol ADMIN
        String loginUsuario = mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                            {
                              "username": "usuario403",
                              "password": "usuario403pass"
                            }
                            """))
                .andExpect(status().isOk())
                .andReturn()
                .getResponse()
                .getContentAsString();

        String userToken = JsonPath.read(loginUsuario, "$.accessToken");

        mockMvc.perform(put("/api/v1/videojuegos/" + videojuegoId)
                        .header("Authorization", "Bearer " + userToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                            {
                              "titulo": "Juego solo para admin",
                              "precio": 49.99,
                              "fechaLanzamiento": "2023-06-01",
                              "estudioId": %d,
                              "detallesPlataforma": {"steam": {"idApp": 654}}
                            }
                            """.formatted(estudioId)))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.status").value(403));
    }
}
