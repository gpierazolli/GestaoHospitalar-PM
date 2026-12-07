package com.hospital.service;

import com.hospital.dto.HistoricoMedico;
import com.hospital.enums.StatusConsulta;
import com.hospital.model.Paciente;
import com.hospital.repository.ConsultaRepository;
import com.hospital.repository.InternacaoRepository;
import com.hospital.repository.PacienteRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class PacienteService extends PersistenteCrudService<Paciente> {
    private final ConsultaRepository consultas;
    private final InternacaoRepository internacoes;

    public PacienteService (PacienteRepository repositorio, ConsultaRepository consultas, InternacaoRepository internacoes) {
        super(repositorio);
        this.consultas = consultas;
        this.internacoes = internacoes;
    }

    @Transactional(readOnly = true)
    public HistoricoMedico consultarHistorico (Long pacienteId) {
        buscar(pacienteId);
        var consultasRealizadas = consultas.findByPacienteIdAndStatusOrderByDataDescHorarioDescIdDesc(
                pacienteId, StatusConsulta.CONCLUIDA).stream().map(HistoricoMedico.ConsultaRealizada::de).toList();
        var internacoesRegistradas = internacoes.findByPacienteIdOrderByDataEntradaDescIdDesc(pacienteId)
                .stream().map(HistoricoMedico.InternacaoRegistrada::de).toList();
        return new HistoricoMedico(consultasRealizadas, internacoesRegistradas);
    }

    @Override 
    protected Long getId (Paciente item) {
        return item.getId(); 
    }
    @Override 
    protected void setId (Paciente item, Long id) {
        item.setId(id); 
    }
    @Override
    protected void validar (Paciente item) {
        super.validar(item);
        if (item.getNome() == null || item.getNome().isBlank()) {
            throw new IllegalArgumentException("O nome do paciente é obrigatório.");
        }
        if (item.getEndereco() != null) {
            String endereco = item.getEndereco().strip();
            if (endereco.length() > 255) {
                throw new IllegalArgumentException("O endereço deve ter até 255 caracteres.");
            }
            item.setEndereco(endereco);
        }
    }
}
