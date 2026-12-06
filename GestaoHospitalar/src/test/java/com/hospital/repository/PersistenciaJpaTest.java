package com.hospital.repository;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.hospital.enums.Prioridade;
import com.hospital.model.AreaCirurgica;
import com.hospital.model.AtendimentoEmergencia;
import com.hospital.model.Cirurgiao;
import com.hospital.model.Consulta;
import com.hospital.model.MedicoEspecialista;
import com.hospital.model.Paciente;
import com.hospital.model.ProcedimentoCirurgico;
import com.hospital.model.Profissional;
import com.hospital.model.SalaCirurgica;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.LinkedHashSet;
import java.util.Set;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.context.annotation.Import;

/** Valida o mapeamento JPA contra um banco H2 real (em memória): tipos, relacionamentos e consultas da agenda. */
@DataJpaTest
@Import(AgendaRepositorioJpa.class)
class PersistenciaJpaTest {
    private static final LocalDate DIA = LocalDate.of(2026, 12, 10);

    @Autowired ProfissionalRepository profissionais;
    @Autowired PacienteRepository pacientes;
    @Autowired EspecialidadeRepository especialidades;
    @Autowired AreaCirurgicaRepository areas;
    @Autowired SalaCirurgicaRepository salas;
    @Autowired AgendaRepositorio agenda;

    @Test
    @DisplayName("persiste especialista com especialidade e cirurgião com várias áreas cirúrgicas")
    void persisteProfissionaisComRelacionamentos() {
        MedicoEspecialista especialista = new MedicoEspecialista();
        especialista.setNome("Dra. Maria");
        especialista.setRegistroProfissional("67890");
        especialista.setEspecialidadeRef(especialidades.save(new com.hospital.model.Especialidade("Cardiologia")));
        Long idEspecialista = profissionais.save(especialista).getId();

        Cirurgiao cirurgiao = new Cirurgiao();
        cirurgiao.setNome("Dra. Helena");
        cirurgiao.setRegistroProfissional("111");
        Set<AreaCirurgica> doCirurgiao = new LinkedHashSet<>();
        doCirurgiao.add(areas.save(new AreaCirurgica("Cardiovascular")));
        doCirurgiao.add(areas.save(new AreaCirurgica("Torácica")));
        cirurgiao.setAreas(doCirurgiao);
        Long idCirurgiao = profissionais.save(cirurgiao).getId();

        profissionais.flush();
        Profissional lidoEspecialista = profissionais.findById(idEspecialista).orElseThrow();
        Profissional lidoCirurgiao = profissionais.findById(idCirurgiao).orElseThrow();

        assertInstanceOf(MedicoEspecialista.class, lidoEspecialista);
        assertEquals("Cardiologia", ((MedicoEspecialista) lidoEspecialista).getEspecialidade());
        assertInstanceOf(Cirurgiao.class, lidoCirurgiao);
        assertEquals(2, ((Cirurgiao) lidoCirurgiao).getAreasCirurgicas().size());
        assertTrue(((Cirurgiao) lidoCirurgiao).habilitadoPara("Torácica"));
    }

    @Test
    @DisplayName("persiste emergência e cirurgia e as encontra pelas consultas da agenda")
    void persisteAtendimentosEConsultasDaAgenda() {
        Paciente paciente = pacientes.save(new Paciente(null, "Ana", "000.000.000-00", "(31) 99999-0000", null));
        Cirurgiao cirurgiao = new Cirurgiao();
        cirurgiao.setNome("Dra. Helena");
        cirurgiao.setRegistroProfissional("111");
        cirurgiao.setAreas(new LinkedHashSet<>(Set.of(areas.save(new AreaCirurgica("Cardiovascular")))));
        profissionais.save(cirurgiao);
        SalaCirurgica sala = salas.save(new SalaCirurgica("Sala 1"));

        AtendimentoEmergencia emergencia = new AtendimentoEmergencia();
        emergencia.setPaciente(paciente);
        emergencia.setProfissional(cirurgiao);
        emergencia.setData(DIA);
        emergencia.setHorario(LocalTime.parse("07:00"));
        emergencia.setPrioridade(Prioridade.CRITICA);
        Consulta salvaEmergencia = agenda.salvar(emergencia);

        ProcedimentoCirurgico cirurgia = new ProcedimentoCirurgico();
        cirurgia.setPaciente(paciente);
        cirurgia.setCirurgiao(cirurgiao);
        cirurgia.setSalaCirurgica(sala);
        cirurgia.setAreaCirurgica("Cardiovascular");
        cirurgia.setDataPrevista(DIA);
        cirurgia.setHorarioPrevisto(LocalTime.parse("08:00"));
        cirurgia.setDuracaoMinutos(90);
        ProcedimentoCirurgico salvaCirurgia = agenda.salvar(cirurgia);

        assertNotNull(salvaEmergencia.getId());
        assertNotNull(salvaCirurgia.getId());
        assertEquals(2, agenda.atendimentosDoProfissional(cirurgiao.getId(), DIA).size());
        assertEquals(2, agenda.atendimentosDoPaciente(paciente.getId(), DIA).size());
        assertEquals(1, agenda.cirurgiasDaSala(sala.getId(), DIA).size());
        assertEquals(0, agenda.atendimentosDoProfissional(cirurgiao.getId(), DIA.plusDays(1)).size());
        assertInstanceOf(AtendimentoEmergencia.class, agenda.buscarConsulta(salvaEmergencia.getId()).orElseThrow());
    }
}
