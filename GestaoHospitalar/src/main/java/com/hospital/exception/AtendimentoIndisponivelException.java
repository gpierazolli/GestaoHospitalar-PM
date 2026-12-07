package com.hospital.exception;

public class AtendimentoIndisponivelException extends RuntimeException {

    public enum Recurso { PROFISSIONAL, PACIENTE, SALA_CIRURGICA }

    private final Recurso recurso;

    public AtendimentoIndisponivelException (Recurso recurso, String mensagem) {
        super(mensagem);
        this.recurso = recurso;
    }

    public Recurso getRecurso () {
        return recurso;
    }
}
