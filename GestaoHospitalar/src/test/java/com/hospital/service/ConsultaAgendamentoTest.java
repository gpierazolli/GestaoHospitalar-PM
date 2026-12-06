package com.hospital.service;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.hospital.enums.Prioridade;
import com.hospital.enums.StatusConsulta;
import com.hospital.exception.AtendimentoIndisponivelException;
import com.hospital.exception.AtendimentoIndisponivelException.Recurso;
import com.hospital.exception.ProfissionalIncompativelException;
import com.hospital.model.AtendimentoEmergencia;
import com.hospital.model.Consulta;
import com.hospital.model.ConsultaEspecializada;
import com.hospital.model.ConsultaRotina;
import com.hospital.model.MedicoClinico;
import com.hospital.model.MedicoEspecialista;
import com.hospital.model.Paciente;
import java.time.LocalDate;
import java.time.LocalTime;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("Agenda de consultas e emergências")
class ConsultaAgendamentoTest extends AgendaTestBase {

    // ---------- sucesso ----------
    @Test
    @DisplayName("agenda consulta de rotina com médico clínico")
    void agendaConsultaDeRotinaComSucesso() {
        Paciente ana = novoPaciente("Ana");
        MedicoClinico carlos = novoClinico("Dr. Carlos");

        Consulta salva = consultaService.cadastrar(rotina(ana, carlos, "08:00"));

        assertNotNull(salva.getId());
        assertEquals(StatusConsulta.AGENDADA, salva.getStatus());
        assertEquals(LocalTime.parse("08:30"), salva.getHorarioFim());
        assertEquals(1, consultaService.listar().size());
    }

    @Test
    @DisplayName("agenda consulta especializada quando a especialidade confere (ignorando acento e caixa)")
    void agendaConsultaEspecializadaComSucesso() {
        Paciente joao = novoPaciente("João");
        MedicoEspecialista maria = novoEspecialista("Dra. Maria", "Cardiologia");

        Consulta salva = consultaService.cadastrar(especializada(joao, maria, "cardiologia", "09:00"));

        assertNotNull(salva.getId());
    }

    @Test
    @DisplayName("agenda emergência e usa 60 minutos como duração padrão")
    void agendaEmergenciaComSucesso() {
        Paciente lucas = novoPaciente("Lucas");
        MedicoClinico carlos = novoClinico("Dr. Carlos");

        Consulta salva = consultaService.cadastrar(emergencia(lucas, carlos, Prioridade.CRITICA, "10:00"));

        assertEquals(LocalTime.parse("11:00"), salva.getHorarioFim());
    }

    @Test
    @DisplayName("atendimentos em sequência (um começa quando o outro termina) não conflitam")
    void permiteAtendimentosEmSequencia() {
        MedicoClinico carlos = novoClinico("Dr. Carlos");
        consultaService.cadastrar(rotina(novoPaciente("Ana"), carlos, "08:00"));

        assertDoesNotThrow(() -> consultaService.cadastrar(rotina(novoPaciente("Bia"), carlos, "08:30")));
    }

    @Test
    @DisplayName("o mesmo profissional pode atender em dias diferentes no mesmo horário")
    void permiteMesmoHorarioEmOutroDia() {
        MedicoClinico carlos = novoClinico("Dr. Carlos");
        Paciente ana = novoPaciente("Ana");
        consultaService.cadastrar(rotina(ana, carlos, "08:00"));

        Consulta outroDia = rotina(novoPaciente("Bia"), carlos, "08:00");
        outroDia.setData(LocalDate.of(2026, 12, 11));

        assertDoesNotThrow(() -> consultaService.cadastrar(outroDia));
    }

    // ---------- conflito de horário ----------
    @Test
    @DisplayName("rejeita horário ocupado do profissional")
    void rejeitaHorarioOcupadoDoProfissional() {
        MedicoClinico carlos = novoClinico("Dr. Carlos");
        consultaService.cadastrar(rotina(novoPaciente("Ana"), carlos, "08:00"));

        AtendimentoIndisponivelException erro = assertThrows(AtendimentoIndisponivelException.class,
                () -> consultaService.cadastrar(rotina(novoPaciente("Bia"), carlos, "08:15")));

        assertEquals(Recurso.PROFISSIONAL, erro.getRecurso());
        assertTrue(erro.getMessage().contains("Dr. Carlos"));
        assertEquals(1, consultaService.listar().size(), "o agendamento rejeitado não pode ser salvo");
    }

    @Test
    @DisplayName("rejeita paciente com dois atendimentos simultâneos")
    void rejeitaPacienteComAtendimentoSimultaneo() {
        Paciente ana = novoPaciente("Ana");
        consultaService.cadastrar(rotina(ana, novoClinico("Dr. Carlos"), "08:00"));

        MedicoEspecialista maria = novoEspecialista("Dra. Maria", "Cardiologia");
        AtendimentoIndisponivelException erro = assertThrows(AtendimentoIndisponivelException.class,
                () -> consultaService.cadastrar(especializada(ana, maria, "Cardiologia", "08:10")));

        assertEquals(Recurso.PACIENTE, erro.getRecurso());
    }

    @Test
    @DisplayName("emergência ocupa o profissional: consulta no meio dela é rejeitada")
    void emergenciaImpedeConsultaDoMesmoProfissional() {
        MedicoClinico carlos = novoClinico("Dr. Carlos");
        consultaService.cadastrar(emergencia(novoPaciente("Lucas"), carlos, Prioridade.ALTA, "09:00"));

        assertThrows(AtendimentoIndisponivelException.class,
                () -> consultaService.cadastrar(rotina(novoPaciente("Ana"), carlos, "09:45")));
    }

    @Test
    @DisplayName("consulta ocupa o profissional: emergência no mesmo horário é rejeitada")
    void consultaImpedeEmergenciaDoMesmoProfissional() {
        MedicoClinico carlos = novoClinico("Dr. Carlos");
        consultaService.cadastrar(rotina(novoPaciente("Ana"), carlos, "09:00"));

        assertThrows(AtendimentoIndisponivelException.class,
                () -> consultaService.cadastrar(emergencia(novoPaciente("Lucas"), carlos, Prioridade.CRITICA, "09:10")));
    }

    @Test
    @DisplayName("consulta cancelada libera o horário")
    void consultaCanceladaLiberaHorario() {
        MedicoClinico carlos = novoClinico("Dr. Carlos");
        Consulta primeira = consultaService.cadastrar(rotina(novoPaciente("Ana"), carlos, "08:00"));
        primeira.setStatus(StatusConsulta.CANCELADA);

        assertDoesNotThrow(() -> consultaService.cadastrar(rotina(novoPaciente("Bia"), carlos, "08:00")));
    }

    @Test
    @DisplayName("editar uma consulta não conflita com ela mesma")
    void atualizarNaoConflitaComElaMesma() {
        MedicoClinico carlos = novoClinico("Dr. Carlos");
        Paciente ana = novoPaciente("Ana");
        Consulta salva = consultaService.cadastrar(rotina(ana, carlos, "08:00"));

        ConsultaRotina alterada = rotina(ana, carlos, "08:10");
        alterada.setStatus(StatusConsulta.CONFIRMADA);

        Consulta resultado = assertDoesNotThrow(() -> consultaService.atualizar(salva.getId(), alterada));
        assertEquals(salva.getId(), resultado.getId());
        assertEquals(StatusConsulta.CONFIRMADA, consultaService.buscar(salva.getId()).getStatus());
    }

    @Test
    @DisplayName("editar para um horário ocupado por outro atendimento é rejeitado")
    void atualizarParaHorarioOcupadoLanca() {
        MedicoClinico carlos = novoClinico("Dr. Carlos");
        consultaService.cadastrar(rotina(novoPaciente("Ana"), carlos, "08:00"));
        Consulta segunda = consultaService.cadastrar(rotina(novoPaciente("Bia"), carlos, "09:00"));

        ConsultaRotina alterada = rotina(segunda.getPaciente(), carlos, "08:20");

        assertThrows(AtendimentoIndisponivelException.class,
                () -> consultaService.atualizar(segunda.getId(), alterada));
    }

    // ---------- compatibilidade do profissional ----------
    @Test
    @DisplayName("consulta de rotina exige médico clínico")
    void rejeitaRotinaComEspecialista() {
        Paciente ana = novoPaciente("Ana");
        MedicoEspecialista maria = novoEspecialista("Dra. Maria", "Cardiologia");

        ProfissionalIncompativelException erro = assertThrows(ProfissionalIncompativelException.class,
                () -> consultaService.cadastrar(rotina(ana, maria, "08:00")));

        assertTrue(erro.getMessage().contains("clínico"));
        assertTrue(consultaService.listar().isEmpty());
    }

    @Test
    @DisplayName("consulta especializada exige a mesma especialidade do profissional")
    void rejeitaEspecialidadeDiferente() {
        Paciente ana = novoPaciente("Ana");
        MedicoEspecialista pedro = novoEspecialista("Dr. Pedro", "Ortopedia");

        ProfissionalIncompativelException erro = assertThrows(ProfissionalIncompativelException.class,
                () -> consultaService.cadastrar(especializada(ana, pedro, "Cardiologia", "08:00")));

        assertTrue(erro.getMessage().contains("Cardiologia"));
    }

    @Test
    @DisplayName("consulta especializada não pode ser feita por médico clínico")
    void rejeitaEspecializadaComClinico() {
        assertThrows(ProfissionalIncompativelException.class,
                () -> consultaService.cadastrar(especializada(novoPaciente("Ana"), novoClinico("Dr. Carlos"), "Cardiologia", "08:00")));
    }

    @Test
    @DisplayName("emergência com especialidade solicitada exige profissional que a atenda")
    void rejeitaEmergenciaComEspecialidadeIncompativel() {
        MedicoEspecialista pedro = novoEspecialista("Dr. Pedro", "Ortopedia");
        AtendimentoEmergencia emergencia = emergencia(novoPaciente("Lucas"), pedro, Prioridade.ALTA, "08:00");
        emergencia.setEspecialidade("Cardiologia");

        assertThrows(ProfissionalIncompativelException.class, () -> consultaService.cadastrar(emergencia));
    }

    @Test
    @DisplayName("incompatibilidade é verificada antes da disponibilidade")
    void incompatibilidadeTemPrioridadeSobreConflito() {
        MedicoEspecialista maria = novoEspecialista("Dra. Maria", "Cardiologia");
        consultaService.cadastrar(especializada(novoPaciente("Ana"), maria, "Cardiologia", "08:00"));

        assertThrows(ProfissionalIncompativelException.class,
                () -> consultaService.cadastrar(rotina(novoPaciente("Bia"), maria, "08:00")));
    }

    // ---------- dados inválidos ----------
    @Test
    @DisplayName("rejeita agendamento sem paciente, profissional, data ou horário")
    void rejeitaDadosObrigatoriosAusentes() {
        ConsultaRotina incompleta = new ConsultaRotina();

        assertThrows(IllegalArgumentException.class, () -> consultaService.cadastrar(incompleta));
    }

    @Test
    @DisplayName("emergência sem prioridade é rejeitada")
    void rejeitaEmergenciaSemPrioridade() {
        AtendimentoEmergencia emergencia = emergencia(novoPaciente("Lucas"), novoClinico("Dr. Carlos"), null, "08:00");

        assertThrows(IllegalArgumentException.class, () -> consultaService.cadastrar(emergencia));
    }

    @Test
    @DisplayName("rejeita paciente ou profissional inexistentes")
    void rejeitaReferenciasInexistentes() {
        Paciente fantasma = new Paciente();
        fantasma.setId(999L);

        assertThrows(IllegalArgumentException.class,
                () -> consultaService.cadastrar(rotina(fantasma, novoClinico("Dr. Carlos"), "08:00")));
    }
}
