package com.hospital.model;

import com.hospital.enums.SituacaoAtendimento;
import com.hospital.enums.TipoAtendimento;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Objects;

public interface Atendimento {
    Long getId ();
    Paciente getPaciente ();
    Profissional getProfissional ();
    LocalDate getData ();
    LocalTime getHorarioInicio ();
    LocalTime getHorarioFim ();
    SituacaoAtendimento getSituacao ();
    TipoAtendimento getTipoAtendimento ();

    default boolean ocupaAgenda () {
        return getSituacao() != null && getSituacao().ocupaAgenda();
    }

    default boolean conflitaCom (Atendimento outro) {
        if (outro == null || getData() == null || !getData().equals(outro.getData())) return false;
        LocalTime inicio = getHorarioInicio();
        LocalTime fim = getHorarioFim();
        LocalTime outroInicio = outro.getHorarioInicio();
        LocalTime outroFim = outro.getHorarioFim();
        if (inicio == null || fim == null || outroInicio == null || outroFim == null) return false;
        return inicio.isBefore(outroFim) && outroInicio.isBefore(fim);
    }

    default boolean mesmoRegistroQue (Atendimento outro) {
        if (outro == null || getId() == null) return false;
        boolean cirurgia = getTipoAtendimento() == TipoAtendimento.CIRURGIA;
        boolean outraCirurgia = outro.getTipoAtendimento() == TipoAtendimento.CIRURGIA;
        return cirurgia == outraCirurgia && Objects.equals(getId(), outro.getId());
    }
}
