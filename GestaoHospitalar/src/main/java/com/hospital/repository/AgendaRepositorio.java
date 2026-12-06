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

/**
 * Porta de acesso aos dados da agenda (consultas, emergências e cirurgias).
 * A implementação real é AgendaRepositorioJpa (banco de dados); nos testes unitários
 * usa-se uma versão em memória, para validar as regras de negócio sem precisar do banco.
 */
public interface AgendaRepositorio {
    Optional<Paciente> buscarPaciente(Long id);

    Optional<Profissional> buscarProfissional(Long id);

    /** Localiza a sala pelo id ou pelo nome (criando-a se ainda não existir). Devolve null se não der para identificar. */
    SalaCirurgica obterSala(SalaCirurgica referencia);

    List<Consulta> listarConsultas();

    Optional<Consulta> buscarConsulta(Long id);

    Consulta salvar(Consulta consulta);

    void excluirConsulta(Long id);

    List<ProcedimentoCirurgico> listarCirurgias();

    Optional<ProcedimentoCirurgico> buscarCirurgia(Long id);

    ProcedimentoCirurgico salvar(ProcedimentoCirurgico cirurgia);

    void excluirCirurgia(Long id);

    /** Consultas, emergências e cirurgias do profissional no dia. */
    List<Atendimento> atendimentosDoProfissional(Long profissionalId, LocalDate data);

    /** Consultas, emergências e cirurgias do paciente no dia. */
    List<Atendimento> atendimentosDoPaciente(Long pacienteId, LocalDate data);

    List<ProcedimentoCirurgico> cirurgiasDaSala(Long salaId, LocalDate data);
}
