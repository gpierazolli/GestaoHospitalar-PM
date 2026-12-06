package com.hospital.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.hospital.util.Textos;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Transient;

@Entity
@DiscriminatorValue("ESPECIALISTA")
public class MedicoEspecialista extends Profissional {
    public MedicoEspecialista() {}

    /** Especialidade persistida (tabela especialidades). */
    @ManyToOne
    @JoinColumn(name = "especialidade_id")
    @JsonIgnore
    private Especialidade especialidadeRef;

    /** Nome recebido pela API; o service o converte na entidade acima antes de salvar. */
    @Transient
    @JsonIgnore
    private String especialidadePendente;

    public String getEspecialidade() { 
        return especialidadeRef != null ? especialidadeRef.getNome() : especialidadePendente; 
    }
    public void setEspecialidade(String especialidade){ 
        this.especialidadePendente = especialidade == null ? null : especialidade.trim();
        if (especialidadeRef != null && !Textos.igual(especialidadeRef.getNome(), especialidade)) {
            this.especialidadeRef = null;
        }
    }

    public Especialidade getEspecialidadeRef() {
        return especialidadeRef;
    }
    public void setEspecialidadeRef(Especialidade especialidadeRef) {
        this.especialidadeRef = especialidadeRef;
    }

    @Override
    public boolean atende(String especialidade) {
        return !Textos.vazio(getEspecialidade()) && Textos.igual(getEspecialidade(), especialidade);
    }
}
