package com.hospital.controller;

import com.hospital.service.UsuarioService;
import java.security.Principal;
import org.springframework.http.CacheControl;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class UsuarioController {
    private final UsuarioService usuarios;

    public UsuarioController (UsuarioService usuarios) {
        this.usuarios = usuarios;
    }

    @PostMapping("/cadastro")
    @ResponseStatus(HttpStatus.CREATED)
    public ContaCriada cadastrar (@RequestBody Cadastro dados) {
        return new ContaCriada(usuarios.cadastrar(dados.usuario(), dados.senha()));
    }

    @GetMapping("/usuario-atual")
    public ResponseEntity<UsuarioAtual> usuarioAtual (Principal principal) {
        return ResponseEntity.ok().cacheControl(CacheControl.noStore()).body(new UsuarioAtual(principal.getName()));
    }

    @GetMapping("/csrf")
    public ResponseEntity<CsrfToken> csrf (CsrfToken token) {
        return ResponseEntity.ok().cacheControl(CacheControl.noStore()).body(token);
    }

    public record Cadastro(String usuario, String senha) {
    }

    public record ContaCriada(String usuario) {
    }

    public record UsuarioAtual(String usuario) {
    }
}
