package com.hospital.enums;

public enum StatusCirurgia {
    AGENDADO, EM_ANDAMENTO, CONCLUIDO, CANCELADO;

    public SituacaoAtendimento toSituacao () {
        switch (this) {
            case AGENDADO: return SituacaoAtendimento.AGENDADO;
            case EM_ANDAMENTO: return SituacaoAtendimento.EM_ATENDIMENTO;
            case CONCLUIDO: return SituacaoAtendimento.CONCLUIDO;
            default: return SituacaoAtendimento.CANCELADO;
        }
    }
}
