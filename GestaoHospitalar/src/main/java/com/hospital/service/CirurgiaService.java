package com.hospital.service;

import com.hospital.exception.ProfissionalIncompativelException;
import com.hospital.model.Cirurgiao;
import com.hospital.model.Paciente;
import com.hospital.model.ProcedimentoCirurgico;
import com.hospital.model.Profissional;
import com.hospital.model.SalaCirurgica;
import com.hospital.repository.AgendaRepositorio;
import com.hospital.util.Textos;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

/** Agendamento de cirurgias: sala, cirurgião, paciente, data, horário e duração. */
@Service
public class CirurgiaService {
    private final AgendaRepositorio agenda;
    private final DisponibilidadeService disponibilidade;

    public CirurgiaService(AgendaRepositorio agenda, DisponibilidadeService disponibilidade) {
        this.agenda = agenda;
        this.disponibilidade = disponibilidade;
    }

    @Transactional(readOnly = true)
    public List<ProcedimentoCirurgico> listar() {
        return agenda.listarCirurgias();
    }

    @Transactional(readOnly = true)
    public ProcedimentoCirurgico buscar(Long id) {
        return agenda.buscarCirurgia(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Registro não encontrado: " + id));
    }

    @Transactional
    public ProcedimentoCirurgico cadastrar(ProcedimentoCirurgico item) {
        // o id vem sempre do banco: ignora o que o cliente enviou (senão a checagem de conflito poderia pular outro registro)
        if (item != null) item.setId(null);
        validar(item);
        return agenda.salvar(item);
    }

    @Transactional
    public ProcedimentoCirurgico atualizar(Long id, ProcedimentoCirurgico item) {
        ProcedimentoCirurgico existente = buscar(id);
        if (item != null) item.setId(id);
        validar(item);
        // dados reais da execução não vêm do formulário de agendamento: preserva os já registrados
        if (item.getDataReal() == null) item.setDataReal(existente.getDataReal());
        if (item.getHorarioReal() == null) item.setHorarioReal(existente.getHorarioReal());
        if (item.getObservacoesPosOperatorias() == null) {
            item.setObservacoesPosOperatorias(existente.getObservacoesPosOperatorias());
        }
        return agenda.salvar(item);
    }

    @Transactional
    public void excluir(Long id) {
        buscar(id);
        agenda.excluirCirurgia(id);
    }

    /**
     * Ordem das regras: dados obrigatórios (400) -> habilitação do cirurgião (422)
     * -> disponibilidade de sala, cirurgião e paciente (409).
     */
    void validar(ProcedimentoCirurgico item) {
        if (item == null) throw new IllegalArgumentException("Corpo da requisição obrigatório.");
        if (item.getPaciente() == null || item.getCirurgiao() == null || item.getSalaCirurgica() == null
                || item.getDataPrevista() == null || item.getHorarioPrevisto() == null) {
            throw new IllegalArgumentException("Paciente, cirurgião, sala, data e horário são obrigatórios.");
        }
        if (Textos.vazio(item.getAreaCirurgica())) {
            throw new IllegalArgumentException("Informe a área cirúrgica do procedimento.");
        }
        if (item.getDuracaoMinutos() <= 0 || !item.getHorarioFim().isAfter(item.getHorarioInicio())) {
            throw new IllegalArgumentException("Duração inválida: a cirurgia deve terminar no mesmo dia.");
        }

        Paciente paciente = agenda.buscarPaciente(item.getPaciente().getId())
                .orElseThrow(() -> new IllegalArgumentException("Paciente não encontrado."));
        Profissional profissional = agenda.buscarProfissional(item.getCirurgiao().getId())
                .orElseThrow(() -> new IllegalArgumentException("Profissional não encontrado."));
        if (!(profissional instanceof Cirurgiao)) {
            throw new ProfissionalIncompativelException(profissional.getNome() + " não é cirurgião.");
        }
        Cirurgiao cirurgiao = (Cirurgiao) profissional;
        SalaCirurgica sala = agenda.obterSala(item.getSalaCirurgica());
        if (sala == null) throw new IllegalArgumentException("Sala cirúrgica não encontrada.");

        item.setPaciente(paciente);
        item.setCirurgiao(cirurgiao);
        item.setSalaCirurgica(sala);

        if (!cirurgiao.habilitadoPara(item.getAreaCirurgica())) {
            throw new ProfissionalIncompativelException(cirurgiao.getNome()
                    + " não possui habilitação na área cirúrgica " + item.getAreaCirurgica() + ".");
        }
        disponibilidade.garantirDisponibilidade(item);
    }
}
