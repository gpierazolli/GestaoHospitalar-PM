package com.hospital.service;

import com.hospital.criterio.CriteriosAtendimento;
import com.hospital.model.Atendimento;
import com.hospital.model.AtendimentoEmergencia;
import com.hospital.model.Consulta;
import com.hospital.repository.AgendaRepositorio;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.function.Predicate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Consultas de atendimentos com filtros (Predicate) e ordenação (Comparator) reutilizáveis. */
@Service
public class AtendimentoService {
    private final AgendaRepositorio agenda;

    public AtendimentoService(AgendaRepositorio agenda) {
        this.agenda = agenda;
    }

    /** Consultas, emergências e cirurgias que atendem ao critério, em ordem de data e horário. */
    @Transactional(readOnly = true)
    public List<Atendimento> buscar(Predicate<Atendimento> criterio) {
        List<Atendimento> todos = new ArrayList<>(agenda.listarConsultas());
        todos.addAll(agenda.listarCirurgias());
        return CriteriosAtendimento.aplicar(todos, criterio, CriteriosAtendimento.porDataHora());
    }

    /** Apenas consultas e emergências (sem cirurgias). */
    @Transactional(readOnly = true)
    public List<Consulta> buscarConsultas(Predicate<Atendimento> criterio) {
        return CriteriosAtendimento.aplicar(agenda.listarConsultas(), criterio, CriteriosAtendimento.porDataHora());
    }

    /** Emergências filtradas e ordenadas pelo Comparator informado (ex.: CriteriosAtendimento.porPrioridade()). */
    @Transactional(readOnly = true)
    public List<AtendimentoEmergencia> buscarEmergencias(Predicate<Atendimento> criterio,
                                                         Comparator<? super AtendimentoEmergencia> ordem) {
        List<AtendimentoEmergencia> emergencias = new ArrayList<>();
        for (Consulta consulta : agenda.listarConsultas()) {
            if (consulta instanceof AtendimentoEmergencia) emergencias.add((AtendimentoEmergencia) consulta);
        }
        return CriteriosAtendimento.aplicar(emergencias, criterio, ordem);
    }
}
