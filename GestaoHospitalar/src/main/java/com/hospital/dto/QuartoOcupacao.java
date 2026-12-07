package com.hospital.dto;

import com.hospital.enums.TipoQuarto;
import com.hospital.model.Quarto;

public record QuartoOcupacao(
        Long id, String numero, Integer andar, TipoQuarto tipo, int capacidade,
        long ocupados, long vagas, boolean disponivel) {

    public static QuartoOcupacao de (Quarto quarto, long ocupados) {
        long vagas = quarto.getCapacidade() - ocupados;
        return new QuartoOcupacao(quarto.getId(), quarto.getNumero(), quarto.getAndar(), quarto.getTipo(),
                quarto.getCapacidade(), ocupados, vagas, vagas > 0);
    }
}
