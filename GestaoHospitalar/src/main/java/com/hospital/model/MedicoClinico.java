package com.hospital.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.hospital.util.Textos;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import jakarta.persistence.Transient;

@Entity
@DiscriminatorValue("CLINICO")
public class MedicoClinico extends Profissional {
    public static final String ESPECIALIDADE = "Clínica Geral";

    // Encaminhamentos ainda não têm tabela própria nesta sprint: ficam apenas em memória.
    @Transient
    @JsonIgnore
    private java.util.List<Encaminhamento> encaminhamentos = new java.util.ArrayList<>();

    public java.util.List<Encaminhamento> getEncaminhamentos() { 
        return encaminhamentos; 
    }
    public void setEncaminhamentos(java.util.List<Encaminhamento> encaminhamentos) {
        this.encaminhamentos = encaminhamentos == null ? new java.util.ArrayList<>() : encaminhamentos;
    }
    public void registrarEncaminhamento(Encaminhamento encaminhamento) {
        if (encaminhamento == null) throw new IllegalArgumentException("Encaminhamento obrigatório.");
        encaminhamento.setMedicoSolicitante(this);
        encaminhamentos.add(encaminhamento);
    }

    public MedicoClinico() {}

    @Override
    public boolean atende(String especialidade) {
        return Textos.igual(ESPECIALIDADE, especialidade);
    }
}
