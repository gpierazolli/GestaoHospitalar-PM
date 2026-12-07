package com.hospital.enums;

import java.util.List;

public enum StatusInternacao {
    ATIVA, ALTA_PREVISTA, ENCERRADA;

    public static final List<StatusInternacao> ATIVOS = List.of(ATIVA, ALTA_PREVISTA);
}
