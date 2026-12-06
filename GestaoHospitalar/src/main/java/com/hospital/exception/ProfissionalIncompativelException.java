package com.hospital.exception;

/**
 * Lançada quando o profissional não é compatível com o atendimento solicitado
 * (tipo de profissional, especialidade ou área cirúrgica).
 */
public class ProfissionalIncompativelException extends RuntimeException {
    public ProfissionalIncompativelException(String mensagem) {
        super(mensagem);
    }
}
