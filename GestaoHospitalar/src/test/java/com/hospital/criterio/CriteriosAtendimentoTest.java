package com.hospital.criterio;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.hospital.enums.Prioridade;
import com.hospital.enums.SituacaoAtendimento;
import com.hospital.enums.StatusCirurgia;
import com.hospital.enums.StatusConsulta;
import com.hospital.enums.TipoAtendimento;
import com.hospital.model.Atendimento;
import com.hospital.model.AtendimentoEmergencia;
import com.hospital.model.Cirurgiao;
import com.hospital.model.Consulta;
import com.hospital.model.ConsultaRotina;
import com.hospital.model.MedicoClinico;
import com.hospital.model.Paciente;
import com.hospital.model.ProcedimentoCirurgico;
import com.hospital.model.Profissional;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.function.Predicate;
import java.util.stream.Collectors;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("Filtros de atendimentos (Predicate e Comparator)")
class CriteriosAtendimentoTest {
    private static final LocalDate DIA = LocalDate.of(2026, 12, 10);

    private Paciente ana;
    private Paciente bia;
    private MedicoClinico carlos;
    private MedicoClinico clara;
    private List<Atendimento> atendimentos;
    private ConsultaRotina anaComCarlos;
    private ConsultaRotina anaCancelada;
    private ConsultaRotina biaComClara;
    private ProcedimentoCirurgico cirurgiaDaAna;
    private AtendimentoEmergencia emergenciaBaixa;
    private AtendimentoEmergencia emergenciaCritica;
    private AtendimentoEmergencia emergenciaAlta;
    private AtendimentoEmergencia outraCritica;

    @BeforeEach
    void montar() {
        ana = paciente(1L, "Ana");
        bia = paciente(2L, "Bia");
        carlos = clinico(10L, "Dr. Carlos");
        clara = clinico(11L, "Dra. Clara");

        anaComCarlos = rotina(1L, ana, carlos, "08:00", StatusConsulta.CONFIRMADA);
        anaCancelada = rotina(2L, ana, carlos, "09:00", StatusConsulta.CANCELADA);
        biaComClara = rotina(3L, bia, clara, "10:00", StatusConsulta.AGENDADA);
        emergenciaBaixa = emergencia(4L, bia, carlos, Prioridade.BAIXA, "11:00");
        emergenciaCritica = emergencia(5L, ana, clara, Prioridade.CRITICA, "12:00");
        emergenciaAlta = emergencia(6L, bia, clara, Prioridade.ALTA, "13:00");
        outraCritica = emergencia(7L, bia, carlos, Prioridade.CRITICA, "07:00");

        Cirurgiao helena = new Cirurgiao();
        helena.setId(20L);
        cirurgiaDaAna = new ProcedimentoCirurgico();
        cirurgiaDaAna.setId(1L);
        cirurgiaDaAna.setPaciente(ana);
        cirurgiaDaAna.setCirurgiao(helena);
        cirurgiaDaAna.setDataPrevista(DIA);
        cirurgiaDaAna.setHorarioPrevisto(LocalTime.parse("14:00"));
        cirurgiaDaAna.setStatus(StatusCirurgia.AGENDADO);

        atendimentos = new ArrayList<>(List.of(anaComCarlos, anaCancelada, biaComClara, emergenciaBaixa,
                emergenciaCritica, emergenciaAlta, outraCritica, cirurgiaDaAna));
    }

    @Test
    @DisplayName("busca todos os atendimentos de um paciente (consultas, emergências e cirurgias)")
    void filtraPorPaciente() {
        List<Atendimento> resultado = CriteriosAtendimento.filtrar(atendimentos, CriteriosAtendimento.doPaciente(1L));

        assertEquals(List.of(anaComCarlos, anaCancelada, emergenciaCritica, cirurgiaDaAna), resultado);
    }

    @Test
    @DisplayName("filtra consultas pelo profissional responsável")
    void filtraPorProfissional() {
        List<Atendimento> resultado = CriteriosAtendimento.filtrar(atendimentos, CriteriosAtendimento.doProfissional(11L));

        assertEquals(List.of(biaComClara, emergenciaCritica, emergenciaAlta), resultado);
    }

    @Test
    @DisplayName("filtra pela situação, unificando os status de consulta e de cirurgia")
    void filtraPorSituacao() {
        assertEquals(List.of(anaCancelada),
                CriteriosAtendimento.filtrar(atendimentos, CriteriosAtendimento.comSituacao(SituacaoAtendimento.CANCELADO)));

        cirurgiaDaAna.cancelar();
        assertEquals(List.of(anaCancelada, cirurgiaDaAna),
                CriteriosAtendimento.filtrar(atendimentos, CriteriosAtendimento.comSituacao(SituacaoAtendimento.de("CANCELADA"))));
    }

    @Test
    @DisplayName("combina critérios sem criar um método para cada combinação")
    void combinaCriterios() {
        Predicate<Atendimento> criterio = CriteriosAtendimento.deParametros(1L, 10L, "cancelada", null);

        assertEquals(List.of(anaCancelada), CriteriosAtendimento.filtrar(atendimentos, criterio));
    }

    @Test
    @DisplayName("sem parâmetros aceita tudo; filtra por tipo quando informado")
    void parametrosOpcionais() {
        assertEquals(atendimentos.size(),
                CriteriosAtendimento.filtrar(atendimentos, CriteriosAtendimento.deParametros(null, null, "", null)).size());
        assertEquals(List.of(cirurgiaDaAna),
                CriteriosAtendimento.filtrar(atendimentos, CriteriosAtendimento.deParametros(null, null, null, "cirurgia")));
        assertEquals(4, CriteriosAtendimento.filtrar(atendimentos,
                CriteriosAtendimento.doTipo(TipoAtendimento.EMERGENCIA)).size());
    }

    @Test
    @DisplayName("situação ou tipo desconhecidos geram erro de validação")
    void parametrosInvalidos() {
        assertThrows(IllegalArgumentException.class, () -> CriteriosAtendimento.deParametros(null, null, "INEXISTENTE", null));
        assertThrows(IllegalArgumentException.class, () -> CriteriosAtendimento.deParametros(null, null, null, "xpto"));
    }

    @Test
    @DisplayName("ordena emergências da prioridade mais alta para a mais baixa; empate pelo horário")
    void ordenaEmergenciasPorPrioridade() {
        List<AtendimentoEmergencia> emergencias = List.of(emergenciaBaixa, emergenciaCritica, emergenciaAlta, outraCritica);

        List<AtendimentoEmergencia> ordenadas = CriteriosAtendimento.aplicar(
                emergencias, a -> true, CriteriosAtendimento.porPrioridade());

        assertEquals(List.of(outraCritica, emergenciaCritica, emergenciaAlta, emergenciaBaixa), ordenadas);
    }

    @Test
    @DisplayName("ordem crescente de prioridade também está disponível")
    void ordenaEmergenciasCrescente() {
        List<AtendimentoEmergencia> emergencias = List.of(emergenciaCritica, emergenciaBaixa, emergenciaAlta);

        List<AtendimentoEmergencia> ordenadas = CriteriosAtendimento.aplicar(
                emergencias, a -> true, CriteriosAtendimento.porPrioridadeCrescente());

        assertEquals(List.of(emergenciaBaixa, emergenciaAlta, emergenciaCritica), ordenadas);
    }

    @Test
    @DisplayName("novos critérios entram sem mexer nos existentes (Predicate e Comparator customizados)")
    void aceitaCriteriosNovos() {
        Predicate<Atendimento> aPartirDoMeioDia = a -> !a.getHorarioInicio().isBefore(LocalTime.NOON);
        Comparator<Atendimento> porNomeDoPaciente = Comparator.comparing(a -> a.getPaciente().getNome());

        List<Atendimento> resultado = CriteriosAtendimento.aplicar(
                atendimentos, aPartirDoMeioDia.and(CriteriosAtendimento.naData(DIA)), porNomeDoPaciente);

        assertEquals(List.of(emergenciaCritica, cirurgiaDaAna, emergenciaAlta),
                resultado.stream().sorted(porNomeDoPaciente.thenComparing(Atendimento::getHorarioInicio)).collect(Collectors.toList()));
        assertTrue(resultado.stream().allMatch(a -> !a.getHorarioInicio().isBefore(LocalTime.NOON)));
    }

    // ---------- fábricas de dados ----------
    private Paciente paciente(Long id, String nome) {
        Paciente p = new Paciente();
        p.setId(id);
        p.setNome(nome);
        return p;
    }

    private MedicoClinico clinico(Long id, String nome) {
        MedicoClinico m = new MedicoClinico();
        m.setId(id);
        m.setNome(nome);
        return m;
    }

    private ConsultaRotina rotina(Long id, Paciente paciente, Profissional profissional, String hora, StatusConsulta status) {
        ConsultaRotina c = new ConsultaRotina();
        preencher(c, id, paciente, profissional, hora);
        c.setStatus(status);
        return c;
    }

    private AtendimentoEmergencia emergencia(Long id, Paciente paciente, Profissional profissional, Prioridade prioridade, String hora) {
        AtendimentoEmergencia e = new AtendimentoEmergencia();
        preencher(e, id, paciente, profissional, hora);
        e.setPrioridade(prioridade);
        return e;
    }

    private void preencher(Consulta c, Long id, Paciente paciente, Profissional profissional, String hora) {
        c.setId(id);
        c.setPaciente(paciente);
        c.setProfissional(profissional);
        c.setData(DIA);
        c.setHorario(LocalTime.parse(hora));
    }
}
