package com.hospital.dto;

import com.hospital.model.Atendimento;
import com.hospital.model.AtendimentoEmergencia;
import com.hospital.model.ProcedimentoCirurgico;
import java.time.LocalDate;
import java.time.LocalTime;

/** Visão única de consulta, emergência ou cirurgia para listagens e filtros. */
public record AtendimentoResumo(
        Long id,
        String categoria,
        String tipo,
        Long pacienteId,
        String pacienteNome,
        Long profissionalId,
        String profissionalNome,
        LocalDate data,
        LocalTime horarioInicio,
        LocalTime horarioFim,
        String situacao,
        String prioridade,
        String sala) {

    public static AtendimentoResumo de(Atendimento a) {
        boolean cirurgia = a instanceof ProcedimentoCirurgico;
        String prioridade = a instanceof AtendimentoEmergencia && ((AtendimentoEmergencia) a).getPrioridade() != null
                ? ((AtendimentoEmergencia) a).getPrioridade().name() : null;
        String sala = cirurgia && ((ProcedimentoCirurgico) a).getSalaCirurgica() != null
                ? ((ProcedimentoCirurgico) a).getSalaCirurgica().getNome() : null;
        return new AtendimentoResumo(
                a.getId(),
                cirurgia ? "CIRURGIA" : "CONSULTA",
                a.getTipoAtendimento().name(),
                a.getPaciente() == null ? null : a.getPaciente().getId(),
                a.getPaciente() == null ? null : a.getPaciente().getNome(),
                a.getProfissional() == null ? null : a.getProfissional().getId(),
                a.getProfissional() == null ? null : a.getProfissional().getNome(),
                a.getData(),
                a.getHorarioInicio(),
                a.getHorarioFim(),
                a.getSituacao() == null ? null : a.getSituacao().name(),
                prioridade,
                sala);
    }
}
