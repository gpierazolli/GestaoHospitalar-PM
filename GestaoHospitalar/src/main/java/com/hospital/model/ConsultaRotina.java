package com.hospital.model;

import com.hospital.enums.TipoAtendimento;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;

@Entity
@DiscriminatorValue("ROTINA")
public class ConsultaRotina extends Consulta {
    @Override
    public boolean profissionalCompativel () {
        return profissional instanceof MedicoClinico;
    }

    @Override
    public String mensagemIncompatibilidade () {
        return "A consulta de rotina deve ser realizada por um médico clínico.";
    }

    @Override
    public boolean validarAtendimento () {
        return paciente != null && profissionalCompativel();
    }

    @Override
    public TipoAtendimento getTipoAtendimento () {
        return TipoAtendimento.ROTINA;
    }
}
