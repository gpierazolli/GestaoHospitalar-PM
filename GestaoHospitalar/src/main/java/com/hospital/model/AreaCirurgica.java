package com.hospital.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "areas_cirurgicas")
public class AreaCirurgica {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 80)
    private String nome;

    public AreaCirurgica () {
    }

    public AreaCirurgica (String nome) {
        this.nome = nome;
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
}
