package com.bruno.sistemaProdutos.catalogo.controller;

import com.bruno.sistemaProdutos.SistemaProdutosApplication;
import com.bruno.sistemaProdutos.catalogo.entity.Categoria;
import com.bruno.sistemaProdutos.catalogo.repository.CategoriaRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.testcontainers.containers.MySQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(
        classes = SistemaProdutosApplication.class,
        properties = "jwt.key=X9k@Lm2#Qv7!pR4$Nz8&Ta1*Yw6%Ud3^Jc5+Hg0=Mf2?Bx9/Kr4~Pe7;Sl1:Do8|Wi3<"
)
@AutoConfigureMockMvc
@Testcontainers
class CategoriaControllerIntegrationTest {

    @Container
    @ServiceConnection
    static MySQLContainer<?> mysql = new MySQLContainer<>("mysql:8.0");

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private CategoriaRepository categoriaRepository;

    @BeforeEach
    void limparBanco() {
        categoriaRepository.deleteAll();
    }

    @Test
    @DisplayName("GET /categoria deve retornar lista com categorias salvas")
    void deveListarCategoriasComSucesso() throws Exception {
        Categoria categoria = new Categoria();
        categoria.setNome("Eletrônicos");
        categoriaRepository.save(categoria);

        mockMvc.perform(get("/categoria"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].nome").value("Eletrônicos"));
    }

    @Test
    @DisplayName("POST /categoria deve criar categoria quando usuário for ADMIN")
    void deveCriarCategoriaQuandoAdmin() throws Exception {
        String body = """
                {
                  "nome": "Livros"
                }
                """;

        mockMvc.perform(post("/categoria")
                        .with(user("admin").roles("ADMIN"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.nome").value("Livros"));
    }

    @Test
    @DisplayName("POST /categoria deve retornar 401 quando usuário não estiver autenticado")
    void naoDeveCriarCategoriaSemAutenticacao() throws Exception {
        String body = """
                {
                  "nome": "Livros"
                }
                """;

        mockMvc.perform(post("/categoria")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isUnauthorized());
    }
}
