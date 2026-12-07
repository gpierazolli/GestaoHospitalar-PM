package com.hospital.enums;

public enum StatusConsulta {
    AGENDADA, CONFIRMADA, EM_ATENDIMENTO, CONCLUIDA, CANCELADA, NAO_COMPARECEU;

    public SituacaoAtendimento toSituacao () {
        switch (this) {
            case AGENDADA: return SituacaoAtendimento.AGENDADO;
            case CONFIRMADA: return SituacaoAtendimento.CONFIRMADO;
            case EM_ATENDIMENTO: return SituacaoAtendimento.EM_ATENDIMENTO;
            case CONCLUIDA: return SituacaoAtendimento.CONCLUIDO;
            case CANCELADA: return SituacaoAtendimento.CANCELADO;
            default: return SituacaoAtendimento.NAO_COMPARECEU;
        }
    }
}
