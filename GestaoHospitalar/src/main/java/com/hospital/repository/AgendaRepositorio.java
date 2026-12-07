package com.hospital.repository;

import com.hospital.model.Atendimento;
import com.hospital.model.Consulta;
import com.hospital.model.Paciente;
import com.hospital.model.ProcedimentoCirurgico;
import com.hospital.model.Profissional;
import com.hospital.model.SalaCirurgica;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface AgendaRepositorio {
    Optional<Paciente> buscarPaciente (Long id);

    Optional<Profissional> buscarProfissional (Long id);

    SalaCirurgica obterSala (SalaCirurgica referencia);

    List<Consulta> listarConsultas ();

    Optional<Consulta> buscarConsulta (Long id);

    Consulta salvar (Consulta consulta);

    void excluirConsulta (Long id);

    List<ProcedimentoCirurgico> listarCirurgias ();

    Optional<ProcedimentoCirurgico> buscarCirurgia (Long id);

    ProcedimentoCirurgico salvar (ProcedimentoCirurgico cirurgia);

    void excluirCirurgia (Long id);

    List<Atendimento> atendimentosDoProfissional (Long profissionalId, LocalDate data);

    List<Atendimento> atendimentosDoPaciente (Long pacienteId, LocalDate data);

    List<ProcedimentoCirurgico> cirurgiasDaSala (Long salaId, LocalDate data);
}
