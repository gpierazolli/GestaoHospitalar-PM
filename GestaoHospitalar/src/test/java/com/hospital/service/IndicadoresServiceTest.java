package com.hospital.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.hospital.dto.QuartoOcupacao;
import com.hospital.enums.StatusCirurgia;
import com.hospital.enums.StatusConsulta;
import com.hospital.enums.TipoAtendimento;
import com.hospital.enums.TipoQuarto;
import com.hospital.model.AtendimentoEmergencia;
import com.hospital.model.Consulta;
import com.hospital.model.ConsultaRotina;
import com.hospital.model.MedicoClinico;
import com.hospital.model.ProcedimentoCirurgico;
import com.hospital.repository.AgendaRepositorio;
import com.hospital.repository.InternacaoRepository;
import com.hospital.repository.PacienteRepository;
import com.hospital.repository.ProfissionalRepository;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.data.domain.Sort;

class IndicadoresServiceTest {
    private final AgendaRepositorio agenda = mock(AgendaRepositorio.class);
    private final ProfissionalRepository profissionais = mock(ProfissionalRepository.class);
    private final QuartoService quartos = mock(QuartoService.class);
    private final IndicadoresService service = new IndicadoresService(new AtendimentoService(agenda), quartos,
            mock(InternacaoRepository.class), mock(PacienteRepository.class), profissionais);

    @Test
    void filtraPeriodoInclusivoEAgrupaAtendimentosPorModalidadeEProfissional () {
        LocalDate inicio = LocalDate.of(2025, 1, 1);
        LocalDate fim = inicio.plusDays(2);
        MedicoClinico medico = medico(1L, "Ana");
        MedicoClinico outroMedico = medico(2L, "Bruno");
        Consulta concluida = new ConsultaRotina();
        configurar(concluida, inicio, StatusConsulta.CONCLUIDA, medico);
        Consulta agendada = new ConsultaRotina();
        configurar(agendada, fim, StatusConsulta.AGENDADA, medico);
        Consulta cancelada = new ConsultaRotina();
        configurar(cancelada, inicio.plusDays(1), StatusConsulta.CANCELADA, medico);
        Consulta foraDoPeriodo = new ConsultaRotina();
        configurar(foraDoPeriodo, fim.plusDays(1), StatusConsulta.CONCLUIDA, outroMedico);
        Consulta emergencia = new AtendimentoEmergencia();
        configurar(emergencia, fim, StatusConsulta.CONCLUIDA, medico);

        ProcedimentoCirurgico cirurgia = new ProcedimentoCirurgico();
        cirurgia.setDataPrevista(inicio);
        cirurgia.setStatus(StatusCirurgia.CONCLUIDO);

        when(agenda.listarConsultas()).thenReturn(List.of(concluida, agendada, cancelada, foraDoPeriodo, emergencia));
        when(agenda.listarCirurgias()).thenReturn(List.of(cirurgia));
        when(profissionais.findAll(any(Sort.class))).thenReturn(List.of(medico, outroMedico));
        when(quartos.listarOcupacoes()).thenReturn(List.of(
                new QuartoOcupacao(1L, "1", 1, TipoQuarto.ENFERMARIA, 2, 1, 1, true),
                new QuartoOcupacao(2L, "2", 1, TipoQuarto.ENFERMARIA, 1, 1, 0, false)));

        var resultado = service.consultar(inicio, fim);

        assertEquals(1, resultado.consultasRealizadas());
        assertEquals(3, resultado.atendimentosPorModalidade().get(TipoAtendimento.ROTINA));
        assertEquals(0, resultado.atendimentosPorModalidade().get(TipoAtendimento.ESPECIALIZADA));
        assertEquals(1, resultado.atendimentosPorModalidade().get(TipoAtendimento.EMERGENCIA));
        assertEquals(1, resultado.atendimentosPorModalidade().get(TipoAtendimento.CIRURGIA));
        assertEquals(4, resultado.atendimentosPorProfissional().get(0).total());
        assertEquals(0, resultado.atendimentosPorProfissional().get(1).total());
        assertEquals(1, resultado.quartosDisponiveis());
        assertEquals(2, resultado.quartosOcupados());
    }

    @Test
    void rejeitaPeriodoInvertido () {
        LocalDate inicio = LocalDate.of(2025, 1, 10);

        assertThrows(IllegalArgumentException.class, () -> service.consultar(inicio, inicio.minusDays(1)));
    }

    private MedicoClinico medico (Long id, String nome) {
        MedicoClinico medico = new MedicoClinico();
        medico.setId(id);
        medico.setNome(nome);
        return medico;
    }

    private void configurar (Consulta consulta, LocalDate data, StatusConsulta status, MedicoClinico medico) {
        consulta.setData(data);
        consulta.setStatus(status);
        consulta.setProfissional(medico);
    }
}
