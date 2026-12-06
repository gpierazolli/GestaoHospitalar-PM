package com.hospital.service;

import com.hospital.exception.ProfissionalIncompativelException;
import com.hospital.model.Consulta;
import com.hospital.model.Paciente;
import com.hospital.model.Profissional;
import com.hospital.repository.AgendaRepositorio;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

/** Agendamento de consultas (rotina e especializada) e emergências. */
@Service
public class ConsultaService {
    private final AgendaRepositorio agenda;
    private final DisponibilidadeService disponibilidade;

    public ConsultaService(AgendaRepositorio agenda, DisponibilidadeService disponibilidade) {
        this.agenda = agenda;
        this.disponibilidade = disponibilidade;
    }

    @Transactional(readOnly = true)
    public List<Consulta> listar() {
        return agenda.listarConsultas();
    }

    @Transactional(readOnly = true)
    public Consulta buscar(Long id) {
        return agenda.buscarConsulta(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Registro não encontrado: " + id));
    }

    @Transactional
    public Consulta cadastrar(Consulta item) {
        // o id vem sempre do banco: ignora o que o cliente enviou (senão a checagem de conflito poderia pular outro registro)
        if (item != null) item.setId(null);
        validar(item);
        return agenda.salvar(item);
    }

    @Transactional
    public Consulta atualizar(Long id, Consulta item) {
        Consulta existente = buscar(id);
        if (item != null && existente.getTipoAtendimento() != item.getTipoAtendimento()) {
            throw new IllegalArgumentException("Não é possível mudar o tipo de um atendimento já agendado.");
        }
        item.setId(id);
        validar(item);
        return agenda.salvar(item);
    }

    @Transactional
    public void excluir(Long id) {
        buscar(id);
        agenda.excluirConsulta(id);
    }

    /**
     * Ordem das regras: dados obrigatórios (400) -> compatibilidade do profissional (422)
     * -> disponibilidade de horário (409).
     */
    void validar(Consulta item) {
        if (item == null) throw new IllegalArgumentException("Corpo da requisição obrigatório.");
        if (item.getPaciente() == null || item.getProfissional() == null
                || item.getData() == null || item.getHorario() == null) {
            throw new IllegalArgumentException("Paciente, profissional, data e horário são obrigatórios.");
        }
        if (item.getDuracaoMinutos() <= 0 || !item.getHorarioFim().isAfter(item.getHorarioInicio())) {
            throw new IllegalArgumentException("Duração inválida: o atendimento deve terminar no mesmo dia.");
        }
        item.validarDadosEspecificos();

        Paciente paciente = agenda.buscarPaciente(item.getPaciente().getId())
                .orElseThrow(() -> new IllegalArgumentException("Paciente não encontrado."));
        Profissional profissional = agenda.buscarProfissional(item.getProfissional().getId())
                .orElseThrow(() -> new IllegalArgumentException("Profissional não encontrado."));
        item.setPaciente(paciente);
        item.setProfissional(profissional);

        if (!item.profissionalCompativel()) {
            throw new ProfissionalIncompativelException(item.mensagemIncompatibilidade());
        }
        disponibilidade.garantirDisponibilidade(item);
    }
}
