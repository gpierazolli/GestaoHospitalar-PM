package com.hospital.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.hospital.enums.StatusInternacao;
import com.hospital.exception.QuartoSemVagasException;
import com.hospital.model.Internacao;
import com.hospital.model.MedicoClinico;
import com.hospital.model.Paciente;
import com.hospital.model.Quarto;
import com.hospital.repository.InternacaoRepository;
import com.hospital.repository.PacienteRepository;
import com.hospital.repository.ProfissionalRepository;
import com.hospital.repository.QuartoRepository;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

class InternacaoServiceTest {
    private static final LocalDate ENTRADA = LocalDate.of(2025, 1, 10);

    private final InternacaoRepository internacoes = mock(InternacaoRepository.class);
    private final PacienteRepository pacientes = mock(PacienteRepository.class);
    private final QuartoRepository quartos = mock(QuartoRepository.class);
    private final ProfissionalRepository profissionais = mock(ProfissionalRepository.class);
    private final InternacaoService service = new InternacaoService(internacoes, pacientes, quartos, profissionais);
    private final Paciente paciente = new Paciente(1L, "Paciente", null, null, null);
    private final MedicoClinico medico = new MedicoClinico();
    private final Quarto quarto = new Quarto();

    @BeforeEach
    void prepararRepositorios () {
        quarto.setId(10L);
        quarto.setNumero("201");
        quarto.setCapacidade(2);
        medico.setId(2L);
        when(profissionais.findById(2L)).thenReturn(Optional.of(medico));
        when(pacientes.bloquearPorId(1L)).thenReturn(Optional.of(paciente));
        when(quartos.bloquearPorId(10L)).thenReturn(Optional.of(quarto));
        when(quartos.capacidadeAtual(10L)).thenReturn(2);
        when(internacoes.save(any())).thenAnswer(chamada -> chamada.getArgument(0));
    }

    @Test
    void podeOcuparOutroLeitoDoMesmoQuarto () {
        ocupantes(internacao(20L, "A"));

        assertEquals("B", service.cadastrar(internacao(null, "B")).getLeito());
    }

    @Test
    void quartoLotadoLancaExcecaoPersonalizada () {
        ocupantes(internacao(20L, "A"), internacao(21L, "B"));

        assertThrows(QuartoSemVagasException.class, () -> service.cadastrar(internacao(null, "C")));
    }

    @Test
    void impedeUsarLeitoOcupadoMesmoComVagasNoQuarto () {
        ocupantes(internacao(20L, "A"));

        var erro = assertThrows(ResponseStatusException.class, () -> service.cadastrar(internacao(null, " a ")));
        assertEquals(HttpStatus.CONFLICT, erro.getStatusCode());
        assertEquals("Esse leito já está ocupado.", erro.getReason());
    }

    @Test
    void impedeDuasInternacoesAtivasDoMesmoPaciente () {
        Internacao ativa = internacao(20L, "A");
        ativa.setStatus(StatusInternacao.ALTA_PREVISTA);
        when(internacoes.findByPacienteId(1L)).thenReturn(List.of(ativa));

        var erro = assertThrows(ResponseStatusException.class, () -> service.cadastrar(internacao(null, "B")));
        assertEquals(HttpStatus.CONFLICT, erro.getStatusCode());
    }

    @Test
    void permiteNovaInternacaoAPartirDaDataDaAltaAnterior () {
        Internacao anterior = internacao(20L, "A");
        anterior.setDataEntrada(ENTRADA.minusDays(2));
        anterior.setDataSaida(ENTRADA);
        anterior.setStatus(StatusInternacao.ENCERRADA);
        when(internacoes.findByPacienteId(1L)).thenReturn(List.of(anterior));

        assertSame(paciente, service.cadastrar(internacao(null, "A")).getPaciente());
    }

    @Test
    void editarMantemLeitoMesmoQuandoQuartoEstaLotado () {
        Internacao atual = internacao(20L, "A");
        ocupantes(atual, internacao(21L, "B"));
        when(internacoes.findByPacienteId(1L)).thenReturn(List.of(atual));
        when(internacoes.bloquearPorId(20L)).thenReturn(Optional.of(atual));

        assertEquals(20L, service.atualizar(20L, internacao(null, "A")).getId());
    }

    @Test
    void registraAltaSemPerderPacienteQuartoOuDataDeEntrada () {
        Internacao atual = internacao(20L, "A");
        when(internacoes.bloquearPorId(20L)).thenReturn(Optional.of(atual));
        LocalDate dataSaida = ENTRADA.plusDays(1);

        Internacao encerrada = service.registrarAlta(20L, dataSaida);

        assertEquals(StatusInternacao.ENCERRADA, encerrada.getStatus());
        assertEquals(dataSaida, encerrada.getDataSaida());
        assertEquals(ENTRADA, encerrada.getDataEntrada());
        assertSame(quarto, encerrada.getQuarto());
        assertSame(paciente, encerrada.getPaciente());
        assertSame(encerrada, service.registrarAlta(20L, dataSaida));
    }

    @Test
    void rejeitaAltaAnteriorAEntrada () {
        Internacao atual = internacao(20L, "A");
        when(internacoes.bloquearPorId(20L)).thenReturn(Optional.of(atual));

        assertThrows(IllegalArgumentException.class, () -> service.registrarAlta(20L, ENTRADA.minusDays(1)));
        assertEquals(StatusInternacao.ATIVA, atual.getStatus());
        assertNull(atual.getDataSaida());
    }

    private void ocupantes (Internacao... registros) {
        when(internacoes.findByQuartoIdAndStatusIn(10L, StatusInternacao.ATIVOS)).thenReturn(List.of(registros));
    }

    private Internacao internacao (Long id, String leito) {
        Internacao item = new Internacao();
        item.setId(id);
        item.setPaciente(paciente);
        item.setMedicoResponsavel(medico);
        item.setQuarto(quarto);
        item.setLeito(leito);
        item.setDataEntrada(ENTRADA);
        return item;
    }
}
