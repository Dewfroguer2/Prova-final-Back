package org.example;

import org.example.repository.RepositoryEventos;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.Instant;
import java.util.List;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(properties = {
        "AUTH0_ISSUER_URI=https://exemplo.us.auth0.com/",
        "AUTH0_AUDIENCE=https://api.artigos"
})
@AutoConfigureMockMvc
class ArtigosApiTest {
    @Autowired MockMvc mvc;
    @Autowired
    RepositoryEventos repository;
    @MockitoBean JwtDecoder decoder;

    @BeforeEach
    void preparar() {
        repository.deleteAll();
        when(decoder.decode(anyString())).thenAnswer(invocation -> {
            String token = invocation.getArgument(0);
            List<String> permissions = token.equals("admin")
                    ? List.of("read:artigos", "create:artigos", "delete:artigos")
                    : List.of("read:artigos");
            return Jwt.withTokenValue(token)
                    .header("alg", "RS256")
                    .subject("auth0|123")
                    .issuedAt(Instant.now())
                    .expiresAt(Instant.now().plusSeconds(300))
                    .claim("permissions", permissions)
                    .claim("https://api.artigos/email", "admin@example.com")
                    .build();
        });
    }

    @Test
    void exigeContaEPermissaoParaCriar() throws Exception {
        mvc.perform(get("/artigos")).andExpect(status().isUnauthorized());
        mvc.perform(get("/artigos").header("Authorization", "Bearer user"))
                .andExpect(status().isOk());
        mvc.perform(post("/artigos").header("Authorization", "Bearer user")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"titulos\":\"Teste\",\"descricao\":\"Descrição\",\"prioridade\":5}"))
                .andExpect(status().isForbidden());
    }

    @Test
    void criadorVemDoTokenEAdminPodeExcluir() throws Exception {
        String body = "{\"titulos\":\"Teste\",\"descricao\":\"Descrição\",\"prioridade\":5,\"email\":\"falso@example.com\"}";
        mvc.perform(post("/artigos").header("Authorization", "Bearer admin")
                        .contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.email").value("admin@example.com"));
        Long id = repository.findAll().getFirst().getId();
        mvc.perform(delete("/artigos/{id}", id).header("Authorization", "Bearer user"))
                .andExpect(status().isForbidden());
        mvc.perform(delete("/artigos/{id}", id).header("Authorization", "Bearer admin"))
                .andExpect(status().isNoContent());
        mvc.perform(delete("/artigos/{id}", id).header("Authorization", "Bearer admin"))
                .andExpect(status().isNotFound());
    }

    @Test
    void rejeitaPrioridadeForaDaFaixa() throws Exception {
        mvc.perform(post("/artigos").header("Authorization", "Bearer admin")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"titulos\":\"Teste\",\"descricao\":\"Descrição\",\"prioridade\":11}"))
                .andExpect(status().isBadRequest());
    }
}
