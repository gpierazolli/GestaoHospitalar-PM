package com.hospital.exception;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(AtendimentoIndisponivelException.class)
    public ProblemDetail indisponivel (AtendimentoIndisponivelException e) {
        ProblemDetail problema = ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, e.getMessage());
        problema.setTitle("Atendimento indisponível");
        problema.setProperty("recurso", e.getRecurso().name());
        return problema;
    }

    @ExceptionHandler(ProfissionalIncompativelException.class)
    public ProblemDetail incompativel (ProfissionalIncompativelException e) {
        ProblemDetail problema = ProblemDetail.forStatusAndDetail(HttpStatus.UNPROCESSABLE_ENTITY, e.getMessage());
        problema.setTitle("Profissional incompatível");
        return problema;
    }

    @ExceptionHandler(QuartoSemVagasException.class)
    public ProblemDetail quartoSemVagas (QuartoSemVagasException e) {
        ProblemDetail problema = ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, e.getMessage());
        problema.setTitle("Quarto sem vagas");
        return problema;
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ProblemDetail dadosInvalidos (IllegalArgumentException e) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, e.getMessage());
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ProblemDetail integridade (DataIntegrityViolationException e) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT,
                "Operação não permitida: o registro está vinculado a outros dados ou duplica um existente.");
    }
}
