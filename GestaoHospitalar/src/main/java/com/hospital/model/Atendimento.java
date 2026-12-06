package com.hospital.model;

import com.hospital.enums.SituacaoAtendimento;
import com.hospital.enums.TipoAtendimento;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Objects;

/**
 * Contrato comum a tudo que ocupa a agenda: consultas, emergências e cirurgias.
 * Permite aplicar as mesmas regras de disponibilidade e os mesmos filtros (Predicate/Comparator).
 */
public interface Atendimento {
    Long getId();
    Paciente getPaciente();
    Profissional getProfissional();
    LocalDate getData();
    LocalTime getHorarioInicio();
    LocalTime getHorarioFim();
    SituacaoAtendimento getSituacao();
    TipoAtendimento getTipoAtendimento();

    default boolean ocupaAgenda() {
        return getSituacao() != null && getSituacao().ocupaAgenda();
    }

    /** Dois atendimentos conflitam se no mesmo dia os intervalos se sobrepõem (encostar no limite não conflita). */
    default boolean conflitaCom(Atendimento outro) {
        if (outro == null || getData() == null || !getData().equals(outro.getData())) return false;
        LocalTime inicio = getHorarioInicio();
        LocalTime fim = getHorarioFim();
        LocalTime outroInicio = outro.getHorarioInicio();
        LocalTime outroFim = outro.getHorarioFim();
        if (inicio == null || fim == null || outroInicio == null || outroFim == null) return false;
        return inicio.isBefore(outroFim) && outroInicio.isBefore(fim);
    }

    /** Mesmo registro (usado para um atendimento não conflitar consigo mesmo ao ser editado). */
    default boolean mesmoRegistroQue(Atendimento outro) {
        if (outro == null || getId() == null) return false;
        boolean cirurgia = getTipoAtendimento() == TipoAtendimento.CIRURGIA;
        boolean outraCirurgia = outro.getTipoAtendimento() == TipoAtendimento.CIRURGIA;
        return cirurgia == outraCirurgia && Objects.equals(getId(), outro.getId());
    }
}
