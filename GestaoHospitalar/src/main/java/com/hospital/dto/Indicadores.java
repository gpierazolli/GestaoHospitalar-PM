package com.hospital.dto;

import com.hospital.enums.TipoAtendimento;
import java.util.List;
import java.util.Map;

public record Indicadores(
        long consultasRealizadas,
        Map<TipoAtendimento, Long> atendimentosPorModalidade,
        List<ContagemProfissional> atendimentosPorProfissional,
        long quartosDisponiveis,
        long quartosOcupados,
        long pacientesCadastrados,
        long profissionaisCadastrados,
        long pacientesInternados,
        long altasPrevistas,
        long novasInternacoesHoje,
        List<AtendimentoResumo> consultasHoje) {

    public record ContagemProfissional(Long id, String nome, long total) {}
}
