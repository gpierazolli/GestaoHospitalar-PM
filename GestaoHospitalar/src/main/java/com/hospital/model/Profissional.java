package com.hospital.model;

import com.fasterxml.jackson.annotation.JsonTypeInfo;
import com.fasterxml.jackson.annotation.JsonSubTypes;
import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorColumn;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Inheritance;
import jakarta.persistence.InheritanceType;
import jakarta.persistence.Table;

@Entity
@Table(name = "profissionais")
@Inheritance(strategy = InheritanceType.SINGLE_TABLE)
@DiscriminatorColumn(name = "tipo_profissional", length = 20)
@JsonTypeInfo(use = JsonTypeInfo.Id.NAME, include = JsonTypeInfo.As.PROPERTY, property = "tipo")
@JsonSubTypes({
    @JsonSubTypes.Type(value = MedicoClinico.class, name = "clinico"),
    @JsonSubTypes.Type(value = MedicoEspecialista.class, name = "especialista"),
    @JsonSubTypes.Type(value = Cirurgiao.class, name = "cirurgiao")
})
public abstract class Profissional {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    protected Long id;

    @Column(nullable = false, length = 120)
    protected String nome;

    @Column(name = "registro_profissional", nullable = false, length = 20)
    protected String registroProfissional;

    @Column(length = 2)
    protected String uf;

    @Column(length = 20)
    protected String telefone;

    @Column(length = 150)
    protected String email;

    public Profissional(){}

    public Profissional(Long id, String nome, String registroProfissional,
                       String telefone, String email) {
        this.id = id;
        this.nome = nome;
        this.registroProfissional = registroProfissional;
        this.telefone = telefone;
        this.email = email;
    }

    /**
     * Polimorfismo: cada tipo de profissional decide se atende a especialidade (ou área) solicitada.
     */
    public abstract boolean atende(String especialidade);

    public Long getId(){ 
        return id; 
    }
    public void setId(Long id){ 
        this.id = id; 
    }
    public String getNome(){ 
        return nome; 
    }
    public void setNome(String nome){ 
        this.nome = nome; 
    }
    public String getRegistroProfissional(){ 
        return registroProfissional; 
    }
    public void setRegistroProfissional(String registroProfissional){ 
        this.registroProfissional = registroProfissional; 
    }
    public String getUf() {
        return uf;
    }
    public void setUf(String uf) {
        this.uf = uf;
    }
    public String getTelefone(){ 
        return telefone; 
    }
    public void setTelefone(String telefone){ 
        this.telefone = telefone; 
    }
    public String getEmail(){ 
        return email; 
    }
    public void setEmail(String email){ 
        this.email = email; 
    }
}
