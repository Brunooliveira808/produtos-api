package com.bruno.sistemaProdutos.auth.controller;

import com.bruno.sistemaProdutos.SistemaProdutosApplication;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.testcontainers.junit.jupiter.Testcontainers;

@SpringBootTest(
        classes = SistemaProdutosApplication.class,
        properties = "jwt.key=X9k@Lm2#Qv7!pR4$Nz8&Ta1*Yw6%Ud3^Jc5+Hg0=Mf2?Bx9/Kr4~Pe7;Sl1:Do8|Wi3<"
)
@AutoConfigureMockMvc
@Testcontainers
class AuthControllerIntegrationTest {
    // TODO: Testes de integração para /auth/register e /auth/login
}
