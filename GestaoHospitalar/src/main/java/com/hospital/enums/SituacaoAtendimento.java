package com.hospital.enums;

public enum SituacaoAtendimento {
    AGENDADO, CONFIRMADO, EM_ATENDIMENTO, CONCLUIDO, CANCELADO, NAO_COMPARECEU;

    public boolean ocupaAgenda () {
        return this != CANCELADO && this != NAO_COMPARECEU;
    }

    public static SituacaoAtendimento de (String texto) {
        if (texto == null || texto.isBlank()) {
            throw new IllegalArgumentException("Situação não informada.");
        }
        String nome = texto.trim().toUpperCase().replace(' ', '_').replace('-', '_');
        try {
            return valueOf(nome);
        } catch (IllegalArgumentException ignorada) {
        }
        try {
            return StatusConsulta.valueOf(nome).toSituacao();
        } catch (IllegalArgumentException ignorada) {
        }
        try {
            return StatusCirurgia.valueOf(nome).toSituacao();
        } catch (IllegalArgumentException ignorada) {
            throw new IllegalArgumentException("Situação inválida: " + texto);
        }
    }
}

