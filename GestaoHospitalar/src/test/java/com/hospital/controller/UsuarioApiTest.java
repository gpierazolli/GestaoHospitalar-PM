package com.hospital.controller;

import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.response.SecurityMockMvcResultMatchers.authenticated;
import static org.springframework.security.test.web.servlet.response.SecurityMockMvcResultMatchers.unauthenticated;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.hospital.repository.UsuarioRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest(properties = {
    "spring.datasource.url=jdbc:h2:mem:usuarios_api;DB_CLOSE_DELAY=-1",
    "spring.datasource.username=sa",
    "spring.jpa.hibernate.ddl-auto=create-drop"
})
@AutoConfigureMockMvc
class UsuarioApiTest {
    @Autowired MockMvc mvc;
    @Autowired ObjectMapper json;
    @Autowired UsuarioRepository usuarios;
    @Autowired PasswordEncoder encoder;

    @Test
    void cadastraComHashEAbreSessaoParaOUsuario () throws Exception {
        mvc.perform(get("/pacientes")).andExpect(status().is3xxRedirection()).andExpect(unauthenticated());
        mvc.perform(get("/usuario-atual")).andExpect(status().is3xxRedirection()).andExpect(unauthenticated());
        var resposta = mvc.perform(get("/csrf")).andExpect(status().isOk()).andReturn();
        var sessao = (MockHttpSession) resposta.getRequest().getSession(false);
        var token = json.readTree(resposta.getResponse().getContentAsString());

        mvc.perform(post("/cadastro").session(sessao)
                        .header(token.get("headerName").asText(), token.get("token").asText())
                        .contentType(MediaType.APPLICATION_JSON).content(dados("Conta.Teste", "senha-ficticia")))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.usuario").value("conta.teste"))
                .andExpect(jsonPath("$.senha").doesNotExist());

        String hash = usuarios.findByNomeUsuario("conta.teste").orElseThrow().getSenhaHash();
        assertNotEquals("senha-ficticia", hash);
        assertTrue(encoder.matches("senha-ficticia", hash));

        var login = mvc.perform(post("/login").session(sessao)
                        .param(token.get("parameterName").asText(), token.get("token").asText())
                        .param("username", "CONTA.TESTE").param("password", "senha-ficticia"))
                .andExpect(redirectedUrl("/dashboard.html"))
                .andExpect(authenticated().withUsername("conta.teste")).andReturn();
        var sessaoAberta = (MockHttpSession) login.getRequest().getSession(false);
        mvc.perform(get("/pacientes").session(sessaoAberta)).andExpect(status().isOk());
        mvc.perform(get("/usuario-atual").session(sessaoAberta))
                .andExpect(status().isOk())
                .andExpect(header().string("Cache-Control", "no-store"))
                .andExpect(jsonPath("$.usuario").value("conta.teste"))
                .andExpect(jsonPath("$.senhaHash").doesNotExist());
        mvc.perform(post("/logout").session(sessaoAberta).with(csrf()))
                .andExpect(redirectedUrl("/index.html")).andExpect(unauthenticated());
    }

    @Test
    void rejeitaCadastroDuplicadoELoginComSenhaErrada () throws Exception {
        mvc.perform(post("/cadastro").with(csrf()).contentType(MediaType.APPLICATION_JSON)
                        .content(dados("usuario.duplo", "senha-ficticia")))
                .andExpect(status().isCreated());
        mvc.perform(post("/cadastro").with(csrf()).contentType(MediaType.APPLICATION_JSON)
                        .content(dados("USUARIO.DUPLO", "outra-senha")))
                .andExpect(status().isConflict()).andExpect(jsonPath("$.detail").value("Este nome de usuário já está em uso."));
        mvc.perform(post("/login").with(csrf()).param("username", "usuario.duplo").param("password", "outra-senha"))
                .andExpect(redirectedUrl("/index.html?erro")).andExpect(unauthenticated());
    }

    @Test
    void exigeCsrfEValidaSenhaNoCadastro () throws Exception {
        mvc.perform(post("/cadastro").contentType(MediaType.APPLICATION_JSON)
                        .content(dados("usuario.sem.csrf", "senha-ficticia")))
                .andExpect(status().isForbidden());
        mvc.perform(post("/cadastro").with(csrf()).contentType(MediaType.APPLICATION_JSON)
                        .content(dados("usuario.senha.curta", "1234567")))
                .andExpect(status().isBadRequest());
    }

    private String dados (String usuario, String senha) {
        return json.createObjectNode().put("usuario", usuario).put("senha", senha).toString();
    }
}
