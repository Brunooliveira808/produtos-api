package com.bruno.sistemaProdutos.catalogo.controller;

import com.bruno.sistemaProdutos.SistemaProdutosApplication;
import com.bruno.sistemaProdutos.catalogo.entity.Categoria;
import com.bruno.sistemaProdutos.catalogo.entity.Produto;
import com.bruno.sistemaProdutos.catalogo.repository.CategoriaRepository;
import com.bruno.sistemaProdutos.catalogo.repository.ProdutoRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.testcontainers.containers.MySQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.math.BigDecimal;
import java.util.List;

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
class ProdutoControllerIntegrationTest {

    @Container
    @ServiceConnection
    static MySQLContainer<?> mysql = new MySQLContainer<>("mysql:8.0");

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ProdutoRepository produtoRepository;

    @Autowired
    private CategoriaRepository categoriaRepository;

    @BeforeEach
    void limparBanco() {
        produtoRepository.deleteAll();
        categoriaRepository.deleteAll();
    }

    @Test
    @DisplayName("GET | Deve listar produtos com sucesso")
    void deveListarProdutosComSucesso() throws Exception {
        Categoria categoria = new Categoria();
        categoria.setNome("Brinquedos");
        categoria = categoriaRepository.save(categoria);

        Produto produto = new Produto();
        produto.setNome("HotWhells");
        produto.setPreco(BigDecimal.valueOf(14.99));
        produto.setCategorias(List.of(categoria));
        produtoRepository.save(produto);

        mockMvc.perform(get("/produto"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].nome").value("HotWhells"));
    }

    @Test
    @DisplayName("POST /produto deve criar produto quando usuário for ADMIN")
    void deveCriarProdutoQuandoAdmin() throws Exception {
        Categoria categoria = new Categoria();
        categoria.setNome("Brinquedos");
        categoria = categoriaRepository.save(categoria);

        String body = """
                {
                  "nome": "HotWhells",
                  "preco": 14.99,
                  "categoriasIds": [%d]
                }
                """.formatted(categoria.getId());

        mockMvc.perform(post("/produto")
                        .with(user("admin").roles("ADMIN"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.nome").value("HotWhells"))
                .andExpect(jsonPath("$.preco").value(14.99));
    }

    @Test
    @DisplayName("POST /produto deve retornar 401 quando usuário não estiver autenticado")
    void naoDeveCriarProdutoSemAutenticacao() throws Exception {
        String body = """
                {
                  "nome": "HotWhells",
                  "preco": 14.99,
                  "categoriasIds": [1]
                }
                """;

        mockMvc.perform(post("/produto")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isUnauthorized());
    }
}
