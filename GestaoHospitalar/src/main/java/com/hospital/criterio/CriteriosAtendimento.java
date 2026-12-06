package com.hospital.criterio;

import com.hospital.enums.SituacaoAtendimento;
import com.hospital.enums.TipoAtendimento;
import com.hospital.model.Atendimento;
import com.hospital.model.AtendimentoEmergencia;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.function.Predicate;
import java.util.stream.Collectors;

/**
 * Critérios reutilizáveis de filtro (Predicate) e ordenação (Comparator) de atendimentos.
 * Novos critérios entram aqui como novas fábricas, sem criar um método de busca para cada combinação.
 */
public final class CriteriosAtendimento {
    private CriteriosAtendimento() {}

    // ---------- Predicates ----------
    public static Predicate<Atendimento> doPaciente(Long pacienteId) {
        return a -> a.getPaciente() != null && Objects.equals(a.getPaciente().getId(), pacienteId);
    }

    public static Predicate<Atendimento> doProfissional(Long profissionalId) {
        return a -> a.getProfissional() != null && Objects.equals(a.getProfissional().getId(), profissionalId);
    }

    public static Predicate<Atendimento> comSituacao(SituacaoAtendimento situacao) {
        return a -> a.getSituacao() == situacao;
    }

    public static Predicate<Atendimento> doTipo(TipoAtendimento tipo) {
        return a -> a.getTipoAtendimento() == tipo;
    }

    public static Predicate<Atendimento> naData(LocalDate data) {
        return a -> Objects.equals(a.getData(), data);
    }

    /** Combina os critérios com E lógico; sem critérios, aceita tudo. */
    public static Predicate<Atendimento> todos(Collection<Predicate<Atendimento>> criterios) {
        return criterios.stream().reduce(a -> true, Predicate::and);
    }

    /**
     * Monta o critério a partir dos parâmetros opcionais da API (nulos ou vazios são ignorados).
     * É o único ponto que traduz "pacienteId=1&situacao=CANCELADA" em Predicates.
     */
    public static Predicate<Atendimento> deParametros(Long pacienteId, Long profissionalId, String situacao, String tipo) {
        List<Predicate<Atendimento>> criterios = new ArrayList<>();
        if (pacienteId != null) criterios.add(doPaciente(pacienteId));
        if (profissionalId != null) criterios.add(doProfissional(profissionalId));
        if (situacao != null && !situacao.isBlank()) criterios.add(comSituacao(SituacaoAtendimento.de(situacao)));
        if (tipo != null && !tipo.isBlank()) criterios.add(doTipo(TipoAtendimento.de(tipo)));
        return todos(criterios);
    }

    // ---------- Comparators ----------
    /** Emergências mais graves primeiro (CRITICA > ALTA > MODERADA > BAIXA); empate: atendimento mais antigo primeiro. */
    public static Comparator<AtendimentoEmergencia> porPrioridade() {
        return Comparator.comparing(AtendimentoEmergencia::getPrioridade, Comparator.nullsLast(Comparator.reverseOrder()))
                .thenComparing(porDataHora());
    }

    public static Comparator<AtendimentoEmergencia> porPrioridadeCrescente() {
        return Comparator.comparing(AtendimentoEmergencia::getPrioridade, Comparator.nullsLast(Comparator.naturalOrder()))
                .thenComparing(porDataHora());
    }

    public static Comparator<Atendimento> porDataHora() {
        return Comparator.comparing(Atendimento::getData, Comparator.nullsLast(Comparator.<LocalDate>naturalOrder()))
                .thenComparing(Atendimento::getHorarioInicio, Comparator.nullsLast(Comparator.<LocalTime>naturalOrder()));
    }

    // ---------- Aplicação ----------
    public static <T> List<T> aplicar(Collection<T> origem, Predicate<? super T> criterio, Comparator<? super T> ordem) {
        return origem.stream().filter(criterio).sorted(ordem).collect(Collectors.toList());
    }

    public static <T> List<T> filtrar(Collection<T> origem, Predicate<? super T> criterio) {
        return origem.stream().filter(criterio).collect(Collectors.toList());
    }
}
