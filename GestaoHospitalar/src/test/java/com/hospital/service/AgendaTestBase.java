package com.hospital.service;

import com.hospital.enums.Prioridade;
import com.hospital.model.AtendimentoEmergencia;
import com.hospital.model.Cirurgiao;
import com.hospital.model.ConsultaEspecializada;
import com.hospital.model.ConsultaRotina;
import com.hospital.model.MedicoClinico;
import com.hospital.model.MedicoEspecialista;
import com.hospital.model.Paciente;
import com.hospital.model.ProcedimentoCirurgico;
import com.hospital.model.Profissional;
import com.hospital.model.SalaCirurgica;
import com.hospital.repository.AgendaRepositorioEmMemoria;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;

/** Monta os services sobre a agenda em memória e oferece construtores de dados para os testes. */
abstract class AgendaTestBase {
    protected static final LocalDate DIA = LocalDate.of(2026, 12, 10);

    protected AgendaRepositorioEmMemoria agenda;
    protected ConsultaService consultaService;
    protected CirurgiaService cirurgiaService;

    @BeforeEach
    void montarServicos() {
        agenda = new AgendaRepositorioEmMemoria();
        DisponibilidadeService disponibilidade = new DisponibilidadeService(agenda);
        consultaService = new ConsultaService(agenda, disponibilidade);
        cirurgiaService = new CirurgiaService(agenda, disponibilidade);
    }

    protected Paciente novoPaciente(String nome) {
        Paciente paciente = new Paciente();
        paciente.setNome(nome);
        return agenda.adicionar(paciente);
    }

    protected MedicoClinico novoClinico(String nome) {
        MedicoClinico medico = new MedicoClinico();
        medico.setNome(nome);
        medico.setRegistroProfissional("1000");
        return agenda.adicionar(medico);
    }

    protected MedicoEspecialista novoEspecialista(String nome, String especialidade) {
        MedicoEspecialista medico = new MedicoEspecialista();
        medico.setNome(nome);
        medico.setRegistroProfissional("2000");
        medico.setEspecialidade(especialidade);
        return agenda.adicionar(medico);
    }

    protected Cirurgiao novoCirurgiao(String nome, String... areas) {
        Cirurgiao cirurgiao = new Cirurgiao();
        cirurgiao.setNome(nome);
        cirurgiao.setRegistroProfissional("3000");
        cirurgiao.setAreasCirurgicas(List.of(areas));
        return agenda.adicionar(cirurgiao);
    }

    protected ConsultaRotina rotina(Paciente paciente, Profissional profissional, String hora) {
        ConsultaRotina consulta = new ConsultaRotina();
        preencher(consulta, paciente, profissional, hora);
        return consulta;
    }

    protected ConsultaEspecializada especializada(Paciente paciente, Profissional profissional, String especialidade, String hora) {
        ConsultaEspecializada consulta = new ConsultaEspecializada();
        consulta.setEspecialidade(especialidade);
        preencher(consulta, paciente, profissional, hora);
        return consulta;
    }

    protected AtendimentoEmergencia emergencia(Paciente paciente, Profissional profissional, Prioridade prioridade, String hora) {
        AtendimentoEmergencia emergencia = new AtendimentoEmergencia();
        emergencia.setPrioridade(prioridade);
        preencher(emergencia, paciente, profissional, hora);
        return emergencia;
    }

    protected ProcedimentoCirurgico cirurgia(Paciente paciente, Cirurgiao cirurgiao, String sala, String area,
                                             String hora, int duracaoMinutos) {
        ProcedimentoCirurgico cirurgia = new ProcedimentoCirurgico();
        cirurgia.setPaciente(paciente);
        cirurgia.setCirurgiao(cirurgiao);
        cirurgia.setSalaCirurgica(new SalaCirurgica(sala));
        cirurgia.setAreaCirurgica(area);
        cirurgia.setDescricao("Procedimento de teste");
        cirurgia.setDataPrevista(DIA);
        cirurgia.setHorarioPrevisto(LocalTime.parse(hora));
        cirurgia.setDuracaoMinutos(duracaoMinutos);
        return cirurgia;
    }

    private void preencher(com.hospital.model.Consulta consulta, Paciente paciente, Profissional profissional, String hora) {
        consulta.setPaciente(paciente);
        consulta.setProfissional(profissional);
        consulta.setData(DIA);
        consulta.setHorario(LocalTime.parse(hora));
        consulta.setMotivo("Teste");
    }
}
