package com.hospital.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.LocalDate;

@Entity
@Table(name = "pacientes")
public class Paciente {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 120)
    private String nome;

    @Column(length = 14)
    private String cpf;

    private LocalDate nascimento;

    @Column(length = 20)
    private String telefone;

    @Column(length = 150)
    private String email;

    @Column(length = 255)
    private String endereco;

    public Paciente () {
    }

    public Paciente (Long id, String nome, String cpf, String telefone, String email) {
        this.id = id;
        this.nome = nome;
        this.cpf = cpf;
        this.telefone = telefone;
        this.email = email;
    }

    public Long getId () {
        return id; 
    }
    public void setId (Long id) {
        this.id = id; 
    }
    public String getNome () {
        return nome; 
    }
    public void setNome (String nome) {
        this.nome = nome; 
    }
    public String getCpf () {
        return cpf; 
    }
    public void setCpf (String cpf) {
        this.cpf = cpf; 
    }
    public LocalDate getNascimento () {
        return nascimento;
    }
    public void setNascimento (LocalDate nascimento) {
        this.nascimento = nascimento;
    }
    public String getTelefone () {
        return telefone; 
    }
    public void setTelefone (String telefone) {
        this.telefone = telefone; 
    }
    public String getEmail () {
        return email; 
    }
    public void setEmail (String email) {
        this.email = email; 
    }
    public String getEndereco () {
        return endereco;
    }
    public void setEndereco (String endereco) {
        this.endereco = endereco;
    }
}
