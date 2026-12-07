package com.hospital.service;

import com.hospital.model.Usuario;
import com.hospital.repository.UsuarioRepository;
import java.nio.charset.StandardCharsets;
import java.util.Locale;
import java.util.regex.Pattern;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class UsuarioService implements UserDetailsService {
    private static final Pattern NOME_USUARIO = Pattern.compile("[a-z0-9._-]{3,32}");
    private final UsuarioRepository usuarios;
    private final PasswordEncoder encoder;

    public UsuarioService (UsuarioRepository usuarios, PasswordEncoder encoder) {
        this.usuarios = usuarios;
        this.encoder = encoder;
    }

    public String cadastrar (String nomeUsuario, String senha) {
        String nome = normalizar(nomeUsuario);
        if (!NOME_USUARIO.matcher(nome).matches()) {
            throw new IllegalArgumentException("Use de 3 a 32 letras sem acento, números, pontos, hífens ou sublinhados no usuário.");
        }
        if (senha == null || senha.isBlank() || senha.codePointCount(0, senha.length()) < 8) {
            throw new IllegalArgumentException("A senha deve ter pelo menos 8 caracteres.");
        }
        if (senha.getBytes(StandardCharsets.UTF_8).length > 72) {
            throw new IllegalArgumentException("A senha é longa demais. Use até 72 bytes.");
        }

        String hash = encoder.encode(senha);
        try {
            usuarios.saveAndFlush(new Usuario(nome, hash));
        } catch (DataIntegrityViolationException erro) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Este nome de usuário já está em uso.", erro);
        }
        return nome;
    }

    @Override
    public UserDetails loadUserByUsername (String nomeUsuario) {
        Usuario usuario = usuarios.findByNomeUsuario(normalizar(nomeUsuario))
                .orElseThrow(() -> new UsernameNotFoundException("Usuário não encontrado."));
        return User.withUsername(usuario.getNomeUsuario()).password(usuario.getSenhaHash()).roles("USUARIO").build();
    }

    private String normalizar (String nome) {
        return nome == null ? "" : nome.strip().toLowerCase(Locale.ROOT);
    }
}
