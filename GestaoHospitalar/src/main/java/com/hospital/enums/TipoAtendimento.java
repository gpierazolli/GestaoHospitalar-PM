package com.hospital.enums;

public enum TipoAtendimento {
    ROTINA("consulta de rotina"),
    ESPECIALIZADA("consulta especializada"),
    EMERGENCIA("atendimento de emergência"),
    CIRURGIA("cirurgia");

    private final String rotulo;

    TipoAtendimento (String rotulo) {
        this.rotulo = rotulo;
    }

    public String getRotulo () {
        return rotulo;
    }

    public static TipoAtendimento de (String texto) {
        if (texto == null || texto.isBlank()) {
            throw new IllegalArgumentException("Tipo de atendimento não informado.");
        }
        String nome = texto.trim().toUpperCase();
        if (nome.startsWith("EMERG")) return EMERGENCIA;
        try {
            return valueOf(nome);
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("Tipo de atendimento inválido: " + texto);
        }
    }
}
