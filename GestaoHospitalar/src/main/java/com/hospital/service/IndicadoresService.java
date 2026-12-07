package com.hospital.service;

import com.hospital.criterio.CriteriosAtendimento;
import com.hospital.dto.AtendimentoResumo;
import com.hospital.dto.Indicadores;
import com.hospital.dto.QuartoOcupacao;
import com.hospital.enums.SituacaoAtendimento;
import com.hospital.enums.StatusInternacao;
import com.hospital.enums.TipoAtendimento;
import com.hospital.model.Atendimento;
import com.hospital.repository.InternacaoRepository;
import com.hospital.repository.PacienteRepository;
import com.hospital.repository.ProfissionalRepository;
import java.time.LocalDate;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.function.Predicate;
import java.util.stream.Collectors;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class IndicadoresService {
    private final AtendimentoService atendimentos;
    private final QuartoService quartos;
    private final InternacaoRepository internacoes;
    private final PacienteRepository pacientes;
    private final ProfissionalRepository profissionais;

    public IndicadoresService (AtendimentoService atendimentos, QuartoService quartos,
            InternacaoRepository internacoes, PacienteRepository pacientes, ProfissionalRepository profissionais) {
        this.atendimentos = atendimentos;
        this.quartos = quartos;
        this.internacoes = internacoes;
        this.pacientes = pacientes;
        this.profissionais = profissionais;
    }

    @Transactional(readOnly = true)
    public Indicadores consultar (LocalDate inicio, LocalDate fim) {
        LocalDate hoje = LocalDate.now();
        LocalDate de = inicio == null ? hoje.withDayOfMonth(1) : inicio;
        LocalDate ate = fim == null ? hoje : fim;
        if (de.isAfter(ate)) {
            throw new IllegalArgumentException("A data inicial deve ser anterior ou igual à data final.");
        }

        Predicate<Atendimento> noPeriodo = CriteriosAtendimento.noPeriodo(de, ate);
        Predicate<Atendimento> naDataDeHoje = CriteriosAtendimento.naData(hoje);
        Predicate<Atendimento> consulta = CriteriosAtendimento.doTipo(TipoAtendimento.ROTINA)
                .or(CriteriosAtendimento.doTipo(TipoAtendimento.ESPECIALIZADA));

        List<Atendimento> registros = atendimentos.buscar(noPeriodo.or(naDataDeHoje));
        List<Atendimento> noIntervalo = CriteriosAtendimento.filtrar(registros, noPeriodo);
        long consultasRealizadas = noIntervalo.stream()
                .filter(consulta.and(CriteriosAtendimento.comSituacao(SituacaoAtendimento.CONCLUIDO)))
                .count();

        Map<TipoAtendimento, Long> modalidades = new EnumMap<>(TipoAtendimento.class);
        for (TipoAtendimento modalidade : TipoAtendimento.values()) {
            modalidades.put(modalidade, 0L);
        }
        noIntervalo.forEach(atendimento -> modalidades.merge(atendimento.getTipoAtendimento(), 1L, Long::sum));

        Map<Long, Long> porId = noIntervalo.stream().filter(a -> a.getProfissional() != null)
                .collect(Collectors.groupingBy(a -> a.getProfissional().getId(), Collectors.counting()));
        List<Indicadores.ContagemProfissional> porProfissional = profissionais.findAll(Sort.by("nome", "id")).stream()
                .map(p -> new Indicadores.ContagemProfissional(p.getId(), p.getNome(), porId.getOrDefault(p.getId(), 0L)))
                .toList();

        List<QuartoOcupacao> ocupacoes = quartos.listarOcupacoes();
        List<AtendimentoResumo> consultasHoje = registros.stream().filter(consulta.and(naDataDeHoje))
                .map(AtendimentoResumo::de).toList();
        return new Indicadores(consultasRealizadas, modalidades, porProfissional,
                ocupacoes.stream().filter(QuartoOcupacao::disponivel).count(),
                ocupacoes.stream().filter(q -> q.ocupados() > 0).count(),
                pacientes.count(), porProfissional.size(),
                internacoes.countByStatusIn(StatusInternacao.ATIVOS),
                internacoes.countByStatus(StatusInternacao.ALTA_PREVISTA),
                internacoes.countByDataEntrada(hoje), consultasHoje);
    }
}
