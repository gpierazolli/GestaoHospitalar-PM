package com.hospital.repository;

import com.hospital.model.Atendimento;
import com.hospital.model.Consulta;
import com.hospital.model.Paciente;
import com.hospital.model.ProcedimentoCirurgico;
import com.hospital.model.Profissional;
import com.hospital.model.SalaCirurgica;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicLong;

/** Implementação em memória da agenda, usada só nos testes unitários das regras de negócio. */
public class AgendaRepositorioEmMemoria implements AgendaRepositorio {
    private final AtomicLong sequencia = new AtomicLong(1);
    private final Map<Long, Paciente> pacientes = new LinkedHashMap<>();
    private final Map<Long, Profissional> profissionais = new LinkedHashMap<>();
    private final Map<Long, SalaCirurgica> salas = new LinkedHashMap<>();
    private final Map<Long, Consulta> consultas = new LinkedHashMap<>();
    private final Map<Long, ProcedimentoCirurgico> cirurgias = new LinkedHashMap<>();

    public Paciente adicionar(Paciente paciente) {
        paciente.setId(sequencia.getAndIncrement());
        pacientes.put(paciente.getId(), paciente);
        return paciente;
    }

    public <P extends Profissional> P adicionar(P profissional) {
        profissional.setId(sequencia.getAndIncrement());
        profissionais.put(profissional.getId(), profissional);
        return profissional;
    }

    @Override
    public Optional<Paciente> buscarPaciente(Long id) {
        return Optional.ofNullable(pacientes.get(id));
    }

    @Override
    public Optional<Profissional> buscarProfissional(Long id) {
        return Optional.ofNullable(profissionais.get(id));
    }

    @Override
    public SalaCirurgica obterSala(SalaCirurgica referencia) {
        if (referencia == null) return null;
        if (referencia.getId() != null) return salas.get(referencia.getId());
        if (referencia.getNome() == null || referencia.getNome().isBlank()) return null;
        return salas.values().stream()
                .filter(s -> s.getNome().equalsIgnoreCase(referencia.getNome().trim()))
                .findFirst()
                .orElseGet(() -> {
                    SalaCirurgica nova = new SalaCirurgica(referencia.getNome().trim());
                    nova.setId(sequencia.getAndIncrement());
                    salas.put(nova.getId(), nova);
                    return nova;
                });
    }

    @Override
    public List<Consulta> listarConsultas() {
        return new ArrayList<>(consultas.values());
    }

    @Override
    public Optional<Consulta> buscarConsulta(Long id) {
        return Optional.ofNullable(consultas.get(id));
    }

    @Override
    public Consulta salvar(Consulta consulta) {
        if (consulta.getId() == null) consulta.setId(sequencia.getAndIncrement());
        consultas.put(consulta.getId(), consulta);
        return consulta;
    }

    @Override
    public void excluirConsulta(Long id) {
        consultas.remove(id);
    }

    @Override
    public List<ProcedimentoCirurgico> listarCirurgias() {
        return new ArrayList<>(cirurgias.values());
    }

    @Override
    public Optional<ProcedimentoCirurgico> buscarCirurgia(Long id) {
        return Optional.ofNullable(cirurgias.get(id));
    }

    @Override
    public ProcedimentoCirurgico salvar(ProcedimentoCirurgico cirurgia) {
        if (cirurgia.getId() == null) cirurgia.setId(sequencia.getAndIncrement());
        cirurgias.put(cirurgia.getId(), cirurgia);
        return cirurgia;
    }

    @Override
    public void excluirCirurgia(Long id) {
        cirurgias.remove(id);
    }

    @Override
    public List<Atendimento> atendimentosDoProfissional(Long profissionalId, LocalDate data) {
        List<Atendimento> resultado = new ArrayList<>();
        consultas.values().stream()
                .filter(c -> c.getProfissional().getId().equals(profissionalId) && c.getData().equals(data))
                .forEach(resultado::add);
        cirurgias.values().stream()
                .filter(c -> c.getCirurgiao().getId().equals(profissionalId) && c.getData().equals(data))
                .forEach(resultado::add);
        return resultado;
    }

    @Override
    public List<Atendimento> atendimentosDoPaciente(Long pacienteId, LocalDate data) {
        List<Atendimento> resultado = new ArrayList<>();
        consultas.values().stream()
                .filter(c -> c.getPaciente().getId().equals(pacienteId) && c.getData().equals(data))
                .forEach(resultado::add);
        cirurgias.values().stream()
                .filter(c -> c.getPaciente().getId().equals(pacienteId) && c.getData().equals(data))
                .forEach(resultado::add);
        return resultado;
    }

    @Override
    public List<ProcedimentoCirurgico> cirurgiasDaSala(Long salaId, LocalDate data) {
        List<ProcedimentoCirurgico> resultado = new ArrayList<>();
        for (ProcedimentoCirurgico c : cirurgias.values()) {
            if (c.getSalaCirurgica().getId().equals(salaId) && c.getData().equals(data)) resultado.add(c);
        }
        return resultado;
    }
}
