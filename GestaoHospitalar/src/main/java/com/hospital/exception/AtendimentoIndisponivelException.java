package com.hospital.exception;

/**
 * Lançada quando o horário solicitado conflita com outro atendimento
 * (consulta, emergência ou cirurgia) do profissional, do paciente ou da sala cirúrgica.
 */
public class AtendimentoIndisponivelException extends RuntimeException {

    public enum Recurso { PROFISSIONAL, PACIENTE, SALA_CIRURGICA }

    private final Recurso recurso;

    public AtendimentoIndisponivelException(Recurso recurso, String mensagem) {
        super(mensagem);
        this.recurso = recurso;
    }

    public Recurso getRecurso() {
        return recurso;
    }
}
