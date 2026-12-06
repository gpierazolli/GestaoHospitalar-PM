package com.hospital.service;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.hospital.enums.Prioridade;
import com.hospital.enums.StatusCirurgia;
import com.hospital.exception.AtendimentoIndisponivelException;
import com.hospital.exception.AtendimentoIndisponivelException.Recurso;
import com.hospital.exception.ProfissionalIncompativelException;
import com.hospital.model.Cirurgiao;
import com.hospital.model.MedicoClinico;
import com.hospital.model.Paciente;
import com.hospital.model.ProcedimentoCirurgico;
import java.time.LocalDate;
import java.time.LocalTime;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("Agendamento de cirurgias")
class CirurgiaAgendamentoTest extends AgendaTestBase {

    // ---------- sucesso ----------
    @Test
    @DisplayName("reserva cirurgia registrando paciente, cirurgião, sala, data, início e término")
    void reservaCirurgiaComSucesso() {
        Paciente ana = novoPaciente("Ana");
        Cirurgiao helena = novoCirurgiao("Dra. Helena", "Cardiovascular");

        ProcedimentoCirurgico salva = cirurgiaService.cadastrar(
                cirurgia(ana, helena, "Sala 1", "Cardiovascular", "08:00", 120));

        assertNotNull(salva.getId());
        assertEquals(ana, salva.getPaciente());
        assertEquals(helena, salva.getCirurgiao());
        assertEquals("Sala 1", salva.getSalaCirurgica().getNome());
        assertNotNull(salva.getSalaCirurgica().getId());
        assertEquals(DIA, salva.getData());
        assertEquals(LocalTime.parse("08:00"), salva.getHorarioInicio());
        assertEquals(LocalTime.parse("10:00"), salva.getHorarioFim());
        assertEquals(StatusCirurgia.AGENDADO, salva.getStatus());
        assertEquals(1, cirurgiaService.listar().size());
    }

    @Test
    @DisplayName("salas diferentes podem operar no mesmo horário")
    void salasDiferentesNaoConflitam() {
        Cirurgiao helena = novoCirurgiao("Dra. Helena", "Cardiovascular");
        Cirurgiao paulo = novoCirurgiao("Dr. Paulo", "Ortopédica");
        cirurgiaService.cadastrar(cirurgia(novoPaciente("Ana"), helena, "Sala 1", "Cardiovascular", "08:00", 120));

        assertDoesNotThrow(() -> cirurgiaService.cadastrar(
                cirurgia(novoPaciente("Bia"), paulo, "Sala 2", "Ortopédica", "08:00", 120)));
    }

    @Test
    @DisplayName("a mesma sala pode ser reservada logo depois do término da cirurgia anterior")
    void salaLivreAposTermino() {
        Cirurgiao helena = novoCirurgiao("Dra. Helena", "Cardiovascular");
        Cirurgiao paulo = novoCirurgiao("Dr. Paulo", "Cardiovascular");
        cirurgiaService.cadastrar(cirurgia(novoPaciente("Ana"), helena, "Sala 1", "Cardiovascular", "08:00", 120));

        assertDoesNotThrow(() -> cirurgiaService.cadastrar(
                cirurgia(novoPaciente("Bia"), paulo, "sala 1", "Cardiovascular", "10:00", 60)));
    }

    // ---------- conflitos ----------
    @Test
    @DisplayName("rejeita sobreposição de horário na mesma sala cirúrgica")
    void conflitoDeHorarioNaSala() {
        Cirurgiao helena = novoCirurgiao("Dra. Helena", "Cardiovascular");
        Cirurgiao paulo = novoCirurgiao("Dr. Paulo", "Cardiovascular");
        cirurgiaService.cadastrar(cirurgia(novoPaciente("Ana"), helena, "Sala 1", "Cardiovascular", "08:00", 120));

        AtendimentoIndisponivelException erro = assertThrows(AtendimentoIndisponivelException.class,
                () -> cirurgiaService.cadastrar(cirurgia(novoPaciente("Bia"), paulo, "Sala 1", "Cardiovascular", "09:30", 60)));

        assertEquals(Recurso.SALA_CIRURGICA, erro.getRecurso());
        assertTrue(erro.getMessage().contains("Sala 1"));
        assertEquals(1, cirurgiaService.listar().size());
    }

    @Test
    @DisplayName("rejeita cirurgião com outra cirurgia no período")
    void conflitoDeHorarioDoProfissional() {
        Cirurgiao helena = novoCirurgiao("Dra. Helena", "Cardiovascular");
        cirurgiaService.cadastrar(cirurgia(novoPaciente("Ana"), helena, "Sala 1", "Cardiovascular", "08:00", 120));

        AtendimentoIndisponivelException erro = assertThrows(AtendimentoIndisponivelException.class,
                () -> cirurgiaService.cadastrar(cirurgia(novoPaciente("Bia"), helena, "Sala 2", "Cardiovascular", "09:00", 60)));

        assertEquals(Recurso.PROFISSIONAL, erro.getRecurso());
    }

    @Test
    @DisplayName("rejeita paciente com outra cirurgia no período")
    void conflitoDeHorarioDoPaciente() {
        Paciente ana = novoPaciente("Ana");
        Cirurgiao helena = novoCirurgiao("Dra. Helena", "Cardiovascular");
        Cirurgiao paulo = novoCirurgiao("Dr. Paulo", "Cardiovascular");
        cirurgiaService.cadastrar(cirurgia(ana, helena, "Sala 1", "Cardiovascular", "08:00", 120));

        AtendimentoIndisponivelException erro = assertThrows(AtendimentoIndisponivelException.class,
                () -> cirurgiaService.cadastrar(cirurgia(ana, paulo, "Sala 2", "Cardiovascular", "09:00", 60)));

        assertEquals(Recurso.PACIENTE, erro.getRecurso());
    }

    @Test
    @DisplayName("consulta ou emergência do cirurgião no período também bloqueia a cirurgia")
    void atendimentoDoCirurgiaoBloqueiaCirurgia() {
        Cirurgiao helena = novoCirurgiao("Dra. Helena", "Cardiovascular");
        consultaService.cadastrar(emergencia(novoPaciente("Lucas"), helena, Prioridade.CRITICA, "09:00"));

        AtendimentoIndisponivelException erro = assertThrows(AtendimentoIndisponivelException.class,
                () -> cirurgiaService.cadastrar(cirurgia(novoPaciente("Ana"), helena, "Sala 1", "Cardiovascular", "08:30", 120)));

        assertEquals(Recurso.PROFISSIONAL, erro.getRecurso());
    }

    @Test
    @DisplayName("consulta do paciente no período bloqueia a cirurgia dele")
    void consultaDoPacienteBloqueiaCirurgia() {
        Paciente ana = novoPaciente("Ana");
        consultaService.cadastrar(rotina(ana, novoClinico("Dr. Carlos"), "09:00"));
        Cirurgiao helena = novoCirurgiao("Dra. Helena", "Cardiovascular");

        AtendimentoIndisponivelException erro = assertThrows(AtendimentoIndisponivelException.class,
                () -> cirurgiaService.cadastrar(cirurgia(ana, helena, "Sala 1", "Cardiovascular", "08:30", 120)));

        assertEquals(Recurso.PACIENTE, erro.getRecurso());
    }

    @Test
    @DisplayName("cirurgia do profissional bloqueia nova emergência dele durante a operação")
    void cirurgiaBloqueiaEmergenciaDoCirurgiao() {
        Cirurgiao helena = novoCirurgiao("Dra. Helena", "Cardiovascular");
        cirurgiaService.cadastrar(cirurgia(novoPaciente("Ana"), helena, "Sala 1", "Cardiovascular", "08:00", 120));

        assertThrows(AtendimentoIndisponivelException.class,
                () -> consultaService.cadastrar(emergencia(novoPaciente("Lucas"), helena, Prioridade.ALTA, "09:00")));
    }

    @Test
    @DisplayName("cirurgia cancelada libera sala, cirurgião e paciente")
    void cirurgiaCanceladaLiberaAgenda() {
        Cirurgiao helena = novoCirurgiao("Dra. Helena", "Cardiovascular");
        ProcedimentoCirurgico primeira = cirurgiaService.cadastrar(
                cirurgia(novoPaciente("Ana"), helena, "Sala 1", "Cardiovascular", "08:00", 120));
        assertTrue(primeira.cancelar());

        assertDoesNotThrow(() -> cirurgiaService.cadastrar(
                cirurgia(novoPaciente("Bia"), helena, "Sala 1", "Cardiovascular", "08:00", 120)));
    }

    // ---------- habilitação ----------
    @Test
    @DisplayName("rejeita cirurgião sem habilitação na área cirúrgica")
    void cirurgiaoSemHabilitacao() {
        Cirurgiao paulo = novoCirurgiao("Dr. Paulo", "Ortopédica");

        ProfissionalIncompativelException erro = assertThrows(ProfissionalIncompativelException.class,
                () -> cirurgiaService.cadastrar(cirurgia(novoPaciente("Ana"), paulo, "Sala 1", "Cardiovascular", "08:00", 120)));

        assertTrue(erro.getMessage().contains("Cardiovascular"));
        assertTrue(cirurgiaService.listar().isEmpty());
    }

    @Test
    @DisplayName("aceita área cirúrgica escrita sem acento ou com outra caixa")
    void habilitacaoIgnoraAcentoECaixa() {
        Cirurgiao paulo = novoCirurgiao("Dr. Paulo", "Ortopédica");

        assertDoesNotThrow(() -> cirurgiaService.cadastrar(
                cirurgia(novoPaciente("Ana"), paulo, "Sala 1", "ortopedica", "08:00", 120)));
    }

    @Test
    @DisplayName("rejeita profissional que não é cirurgião")
    void profissionalQueNaoECirurgiao() {
        MedicoClinico carlos = novoClinico("Dr. Carlos");
        ProcedimentoCirurgico cirurgia = cirurgia(novoPaciente("Ana"), null, "Sala 1", "Cardiovascular", "08:00", 120);
        // monta a referência com o id de um clínico, como faria um JSON mal formado
        Cirurgiao referencia = new Cirurgiao();
        referencia.setId(carlos.getId());
        cirurgia.setCirurgiao(referencia);

        assertThrows(ProfissionalIncompativelException.class, () -> cirurgiaService.cadastrar(cirurgia));
    }

    // ---------- edição e dados inválidos ----------
    @Test
    @DisplayName("editar a cirurgia não conflita com ela mesma e preserva os dados reais da execução")
    void atualizarPreservaDadosReais() {
        Paciente ana = novoPaciente("Ana");
        Cirurgiao helena = novoCirurgiao("Dra. Helena", "Cardiovascular");
        ProcedimentoCirurgico salva = cirurgiaService.cadastrar(cirurgia(ana, helena, "Sala 1", "Cardiovascular", "08:00", 120));
        salva.setDataReal(LocalDate.of(2026, 12, 10));
        salva.setHorarioReal(LocalTime.parse("08:05"));

        ProcedimentoCirurgico alterada = cirurgia(ana, helena, "Sala 1", "Cardiovascular", "08:30", 90);
        ProcedimentoCirurgico resultado = cirurgiaService.atualizar(salva.getId(), alterada);

        assertEquals(salva.getId(), resultado.getId());
        assertEquals(LocalTime.parse("10:00"), resultado.getHorarioFim());
        assertEquals(LocalTime.parse("08:05"), resultado.getHorarioReal());
    }

    @Test
    @DisplayName("rejeita cirurgia sem sala, sem área ou com duração inválida")
    void rejeitaDadosInvalidos() {
        Paciente ana = novoPaciente("Ana");
        Cirurgiao helena = novoCirurgiao("Dra. Helena", "Cardiovascular");

        ProcedimentoCirurgico semSala = cirurgia(ana, helena, "Sala 1", "Cardiovascular", "08:00", 120);
        semSala.setSalaCirurgica(null);
        assertThrows(IllegalArgumentException.class, () -> cirurgiaService.cadastrar(semSala));

        ProcedimentoCirurgico semArea = cirurgia(ana, helena, "Sala 1", " ", "08:00", 120);
        assertThrows(IllegalArgumentException.class, () -> cirurgiaService.cadastrar(semArea));

        ProcedimentoCirurgico duracaoZero = cirurgia(ana, helena, "Sala 1", "Cardiovascular", "08:00", 0);
        assertThrows(IllegalArgumentException.class, () -> cirurgiaService.cadastrar(duracaoZero));

        ProcedimentoCirurgico viraODia = cirurgia(ana, helena, "Sala 1", "Cardiovascular", "23:00", 120);
        assertThrows(IllegalArgumentException.class, () -> cirurgiaService.cadastrar(viraODia));

        assertTrue(cirurgiaService.listar().isEmpty());
        assertNull(semSala.getId());
    }
}
