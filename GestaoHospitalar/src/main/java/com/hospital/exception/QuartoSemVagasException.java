package com.hospital.exception;

public class QuartoSemVagasException extends RuntimeException {
    public QuartoSemVagasException (String numero) {
        super("O quarto " + numero + " não possui vagas disponíveis.");
    }
}
