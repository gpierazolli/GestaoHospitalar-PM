package com.hospital.model;

import com.hospital.enums.TipoQuarto;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "quartos")
public class Quarto {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 10)
    private String numero;

    private Integer andar;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private TipoQuarto tipo;

    @Column(nullable = false)
    private int capacidade = 1;

    public Long getId () {
        return id;
    }

    public void setId (Long id) {
        this.id = id;
    }

    public String getNumero () {
        return numero;
    }

    public void setNumero (String numero) {
        this.numero = numero;
    }

    public Integer getAndar () {
        return andar;
    }

    public void setAndar (Integer andar) {
        this.andar = andar;
    }

    public TipoQuarto getTipo () {
        return tipo;
    }

    public void setTipo (TipoQuarto tipo) {
        this.tipo = tipo;
    }

    public int getCapacidade () {
        return capacidade;
    }

    public void setCapacidade (int capacidade) {
        this.capacidade = capacidade;
    }
}
