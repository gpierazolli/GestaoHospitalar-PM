package com.hospital.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "usuarios")
public class Usuario {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "nome_usuario", nullable = false, unique = true, length = 32)
    private String nomeUsuario;

    @Column(name = "senha_hash", nullable = false, length = 60)
    private String senhaHash;

    protected Usuario () {
    }

    public Usuario (String nomeUsuario, String senhaHash) {
        this.nomeUsuario = nomeUsuario;
        this.senhaHash = senhaHash;
    }

    public String getNomeUsuario () {
        return nomeUsuario;
    }

    public String getSenhaHash () {
        return senhaHash;
    }
}
