package com.hospital.enums;

/** Situação comum a consultas, emergências e cirurgias, usada nos filtros e na verificação de agenda. */
public enum SituacaoAtendimento {
    AGENDADO, CONFIRMADO, EM_ATENDIMENTO, CONCLUIDO, CANCELADO, NAO_COMPARECEU;

    /** Atendimentos cancelados ou com falta do paciente não ocupam mais o horário. */
    public boolean ocupaAgenda() {
        return this != CANCELADO && this != NAO_COMPARECEU;
    }

    /** Aceita o nome desta enum ou o de StatusConsulta/StatusCirurgia (ex.: CANCELADA, EM_ANDAMENTO). */
    public static SituacaoAtendimento de(String texto) {
        if (texto == null || texto.isBlank()) {
            throw new IllegalArgumentException("Situação não informada.");
        }
        String nome = texto.trim().toUpperCase().replace(' ', '_').replace('-', '_');
        try {
            return valueOf(nome);
        } catch (IllegalArgumentException ignorada) {
            // tenta os enums específicos
        }
        try {
            return StatusConsulta.valueOf(nome).toSituacao();
        } catch (IllegalArgumentException ignorada) {
            // tenta o próximo
        }
        try {
            return StatusCirurgia.valueOf(nome).toSituacao();
        } catch (IllegalArgumentException ignorada) {
            throw new IllegalArgumentException("Situação inválida: " + texto);
        }
    }
}

