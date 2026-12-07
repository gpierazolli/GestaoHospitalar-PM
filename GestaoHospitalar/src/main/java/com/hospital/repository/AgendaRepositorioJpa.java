package com.hospital.repository;

import com.hospital.model.Atendimento;
import com.hospital.model.Consulta;
import com.hospital.model.Paciente;
import com.hospital.model.ProcedimentoCirurgico;
import com.hospital.model.Profissional;
import com.hospital.model.SalaCirurgica;
import com.hospital.util.Textos;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Repository;

@Repository
public class AgendaRepositorioJpa implements AgendaRepositorio {
    private final PacienteRepository pacientes;
    private final ProfissionalRepository profissionais;
    private final SalaCirurgicaRepository salas;
    private final ConsultaRepository consultas;
    private final ProcedimentoCirurgicoRepository cirurgias;

    public AgendaRepositorioJpa (PacienteRepository pacientes, ProfissionalRepository profissionais,
                                SalaCirurgicaRepository salas, ConsultaRepository consultas,
                                ProcedimentoCirurgicoRepository cirurgias) {
        this.pacientes = pacientes;
        this.profissionais = profissionais;
        this.salas = salas;
        this.consultas = consultas;
        this.cirurgias = cirurgias;
    }

    @Override
    public Optional<Paciente> buscarPaciente (Long id) {
        return id == null ? Optional.empty() : pacientes.findById(id);
    }

    @Override
    public Optional<Profissional> buscarProfissional (Long id) {
        return id == null ? Optional.empty() : profissionais.findById(id);
    }

    @Override
    public SalaCirurgica obterSala (SalaCirurgica referencia) {
        if (referencia == null) return null;
        if (referencia.getId() != null) return salas.findById(referencia.getId()).orElse(null);
        if (Textos.vazio(referencia.getNome())) return null;
        String nome = referencia.getNome().trim();
        return salas.findByNomeIgnoreCase(nome).orElseGet(() -> salas.save(new SalaCirurgica(nome)));
    }

    @Override
    public List<Consulta> listarConsultas () {
        return consultas.findAll();
    }

    @Override
    public Optional<Consulta> buscarConsulta (Long id) {
        return consultas.findById(id);
    }

    @Override
    public Consulta salvar (Consulta consulta) {
        return consultas.save(consulta);
    }

    @Override
    public void excluirConsulta (Long id) {
        consultas.deleteById(id);
    }

    @Override
    public List<ProcedimentoCirurgico> listarCirurgias () {
        return cirurgias.findAll();
    }

    @Override
    public Optional<ProcedimentoCirurgico> buscarCirurgia (Long id) {
        return cirurgias.findById(id);
    }

    @Override
    public ProcedimentoCirurgico salvar (ProcedimentoCirurgico cirurgia) {
        return cirurgias.save(cirurgia);
    }

    @Override
    public void excluirCirurgia (Long id) {
        cirurgias.deleteById(id);
    }

    @Override
    public List<Atendimento> atendimentosDoProfissional (Long profissionalId, LocalDate data) {
        List<Atendimento> resultado = new ArrayList<>(consultas.findByProfissionalIdAndData(profissionalId, data));
        resultado.addAll(cirurgias.findByCirurgiaoIdAndDataPrevista(profissionalId, data));
        return resultado;
    }

    @Override
    public List<Atendimento> atendimentosDoPaciente (Long pacienteId, LocalDate data) {
        List<Atendimento> resultado = new ArrayList<>(consultas.findByPacienteIdAndData(pacienteId, data));
        resultado.addAll(cirurgias.findByPacienteIdAndDataPrevista(pacienteId, data));
        return resultado;
    }

    @Override
    public List<ProcedimentoCirurgico> cirurgiasDaSala (Long salaId, LocalDate data) {
        return cirurgias.findBySalaCirurgicaIdAndDataPrevista(salaId, data);
    }
}
