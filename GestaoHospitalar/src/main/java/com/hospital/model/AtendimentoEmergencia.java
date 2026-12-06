package com.hospital.model;

import com.hospital.enums.Prioridade;
import com.hospital.enums.TipoAtendimento;
import com.hospital.util.Textos;
import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;

@Entity
@DiscriminatorValue("EMERGENCIA")
public class AtendimentoEmergencia extends Consulta {
    public static final int DURACAO_PADRAO_MINUTOS = 60;

    @Enumerated(EnumType.STRING)
    @Column(length = 20)
    private Prioridade prioridade;

    /** Opcional: quando informada, o profissional precisa atendê-la. */
    @Column(length = 80)
    private String especialidade;

    public AtendimentoEmergencia() {
        this.duracaoMinutos = DURACAO_PADRAO_MINUTOS;
    }

    public Prioridade getPrioridade(){ 
        return prioridade; 
    }
    public void setPrioridade(Prioridade prioridade){ 
        this.prioridade = prioridade; 
    }
    public String getEspecialidade() {
        return especialidade;
    }
    public void setEspecialidade(String especialidade) {
        this.especialidade = especialidade;
    }

    @Override
    public void validarDadosEspecificos() {
        if (prioridade == null) {
            throw new IllegalArgumentException("Informe a prioridade da emergência.");
        }
    }

    @Override
    public boolean profissionalCompativel() {
        return profissional != null && (Textos.vazio(especialidade) || profissional.atende(especialidade));
    }

    @Override
    public String mensagemIncompatibilidade() {
        String nome = profissional == null ? "O profissional" : profissional.getNome();
        return nome + " não atende a especialidade solicitada (" + especialidade + ").";
    }

    @Override
    public boolean validarAtendimento() {
        return paciente != null && prioridade != null && profissionalCompativel();
    }

    @Override
    public TipoAtendimento getTipoAtendimento() {
        return TipoAtendimento.EMERGENCIA;
    }
}
