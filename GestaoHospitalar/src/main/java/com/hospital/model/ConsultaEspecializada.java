package com.hospital.model;

import com.hospital.enums.TipoAtendimento;
import com.hospital.util.Textos;
import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;

@Entity
@DiscriminatorValue("ESPECIALIZADA")
public class ConsultaEspecializada extends Consulta {
    @Column(length = 80)
    private String especialidade;

    public String getEspecialidade () {
        return especialidade;
    }
    public void setEspecialidade (String especialidade) {
        this.especialidade = especialidade;
    }

    @Override
    public void validarDadosEspecificos () {
        if (Textos.vazio(especialidade)) {
            throw new IllegalArgumentException("Informe a especialidade da consulta.");
        }
    }

    @Override
    public boolean profissionalCompativel () {
        return profissional instanceof MedicoEspecialista
                && especialidade != null
                && profissional.atende(especialidade);
    }

    @Override
    public String mensagemIncompatibilidade () {
        String nome = profissional == null ? "O profissional" : profissional.getNome();
        return nome + " não atende a especialidade solicitada (" + especialidade + ").";
    }

    @Override
    public boolean validarAtendimento () {
        return paciente != null && profissionalCompativel();
    }

    @Override
    public TipoAtendimento getTipoAtendimento () {
        return TipoAtendimento.ESPECIALIZADA;
    }
}
