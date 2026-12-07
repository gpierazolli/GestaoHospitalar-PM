package com.hospital.service;

import com.hospital.enums.StatusInternacao;
import com.hospital.exception.QuartoSemVagasException;
import com.hospital.model.Internacao;
import com.hospital.model.Paciente;
import com.hospital.model.Quarto;
import com.hospital.repository.InternacaoRepository;
import com.hospital.repository.PacienteRepository;
import com.hospital.repository.ProfissionalRepository;
import com.hospital.repository.QuartoRepository;
import java.time.LocalDate;
import java.util.List;
import java.util.Objects;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class InternacaoService extends PersistenteCrudService<Internacao> {
    private final InternacaoRepository internacoes;
    private final PacienteRepository pacientes;
    private final QuartoRepository quartos;
    private final ProfissionalRepository profissionais;

    public InternacaoService (InternacaoRepository internacoes, PacienteRepository pacientes,
                            QuartoRepository quartos, ProfissionalRepository profissionais) {
        super(internacoes);
        this.internacoes = internacoes;
        this.pacientes = pacientes;
        this.quartos = quartos;
        this.profissionais = profissionais;
    }

    @Override
    protected Long getId (Internacao item) {
        return item.getId();
    }

    @Override
    protected void setId (Internacao item, Long id) {
        item.setId(id);
    }

    @Override
    protected void validar (Internacao item) {
        super.validar(item);
        if (item.getPaciente() == null || item.getPaciente().getId() == null
                || item.getQuarto() == null || item.getQuarto().getId() == null
                || item.getDataEntrada() == null || item.getStatus() == null) {
            throw new IllegalArgumentException("Paciente, quarto, data de entrada e situação são obrigatórios.");
        }
        if (item.getLeito() == null || item.getLeito().isBlank() || item.getLeito().strip().length() > 10) {
            throw new IllegalArgumentException("Informe um leito com até 10 caracteres.");
        }
        item.setLeito(item.getLeito().strip());

        LocalDate previsao = item.getDataPrevistaAlta();
        if (item.getStatus() == StatusInternacao.ALTA_PREVISTA && previsao == null) {
            throw new IllegalArgumentException("Informe a data prevista de alta.");
        }
        if (previsao != null && previsao.isBefore(item.getDataEntrada())) {
            throw new IllegalArgumentException("A data prevista de alta não pode ser anterior à entrada.");
        }
        if (item.getObservacoes() != null && item.getObservacoes().length() > 1000) {
            throw new IllegalArgumentException("As observações devem ter até 1000 caracteres.");
        }

        if (!item.estaAtiva()) {
            validarDataSaida(item.getDataEntrada(), item.getDataSaida());
        } else if (item.getDataSaida() != null) {
            throw new IllegalArgumentException("Use o registro de alta para informar uma data de saída.");
        }
    }

    @Override
    protected void preparar (Internacao item) {
        if (item.getMedicoResponsavel() == null || item.getMedicoResponsavel().getId() == null) {
            throw new IllegalArgumentException("Informe o médico responsável pela internação.");
        }

        Paciente paciente = pacientes.bloquearPorId(item.getPaciente().getId())
                .orElseThrow(() -> new IllegalArgumentException("Paciente não encontrado."));
        Quarto quarto = quartos.bloquearPorId(item.getQuarto().getId())
                .orElseThrow(() -> new IllegalArgumentException("Quarto não encontrado."));
        item.setPaciente(paciente);
        item.setQuarto(quarto);

        Long medicoId = item.getMedicoResponsavel().getId();
        item.setMedicoResponsavel(profissionais.findById(medicoId)
                .orElseThrow(() -> new IllegalArgumentException("Médico responsável não encontrado.")));

        if (temInternacaoSobreposta(item)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "O paciente já possui uma internação nesse período.");
        }
        if (item.estaAtiva()) {
            validarVaga(item);
        }
    }

    private boolean temInternacaoSobreposta (Internacao nova) {
        return internacoes.findByPacienteId(nova.getPaciente().getId()).stream()
                .filter(atual -> !Objects.equals(atual.getId(), nova.getId()))
                .anyMatch(atual -> (atual.getDataSaida() == null || nova.getDataEntrada().isBefore(atual.getDataSaida()))
                        && (nova.getDataSaida() == null || atual.getDataEntrada().isBefore(nova.getDataSaida())));
    }

    private void validarVaga (Internacao item) {
        Long quartoId = item.getQuarto().getId();
        List<Internacao> ocupantes = internacoes.findByQuartoIdAndStatusIn(quartoId, StatusInternacao.ATIVOS)
                .stream().filter(atual -> !Objects.equals(atual.getId(), item.getId())).toList();
        if (ocupantes.size() >= quartos.capacidadeAtual(quartoId)) {
            throw new QuartoSemVagasException(item.getQuarto().getNumero());
        }
        if (ocupantes.stream().anyMatch(atual -> atual.getLeito().equalsIgnoreCase(item.getLeito()))) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Esse leito já está ocupado.");
        }
    }

    @Override
    @Transactional
    public Internacao atualizar (Long id, Internacao item) {
        Internacao atual = bloquear(id);
        validar(item);
        if (!item.estaAtiva()) {
            return encerrar(atual, item.getDataSaida());
        }
        if (!atual.estaAtiva()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Uma internação encerrada não pode ser reaberta.");
        }

        item.setId(id);
        preparar(item);
        return internacoes.save(item);
    }

    @Transactional
    public Internacao registrarAlta (Long id, LocalDate dataSaida) {
        Internacao atual = bloquear(id);
        if (dataSaida == null && !atual.estaAtiva()) return atual;
        return encerrar(atual, dataSaida == null ? LocalDate.now() : dataSaida);
    }

    private Internacao encerrar (Internacao atual, LocalDate dataSaida) {
        if (!atual.estaAtiva()) {
            if (atual.getDataSaida().equals(dataSaida)) return atual;
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Esta internação já foi encerrada.");
        }
        validarDataSaida(atual.getDataEntrada(), dataSaida);
        atual.setDataSaida(dataSaida);
        atual.setStatus(StatusInternacao.ENCERRADA);
        return atual;
    }

    private void validarDataSaida (LocalDate entrada, LocalDate saida) {
        if (saida == null || saida.isBefore(entrada) || saida.isAfter(LocalDate.now())) {
            throw new IllegalArgumentException("Informe uma data de saída entre a data de entrada e hoje.");
        }
    }

    @Override
    @Transactional
    public void excluir (Long id) {
        Internacao item = bloquear(id);
        if (!item.estaAtiva()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Uma internação encerrada faz parte do histórico.");
        }
        internacoes.delete(item);
    }

    private Internacao bloquear (Long id) {
        return internacoes.bloquearPorId(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Internação não encontrada: " + id));
    }
}
