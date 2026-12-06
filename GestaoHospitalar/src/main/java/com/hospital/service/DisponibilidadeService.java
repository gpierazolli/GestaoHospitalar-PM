package com.hospital.service;

import com.hospital.exception.AtendimentoIndisponivelException;
import com.hospital.exception.AtendimentoIndisponivelException.Recurso;
import com.hospital.model.Atendimento;
import com.hospital.model.ProcedimentoCirurgico;
import com.hospital.repository.AgendaRepositorio;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Service;

/**
 * Regra central da agenda: profissional, paciente e sala cirúrgica não podem ter
 * dois atendimentos ao mesmo tempo. Consultas, emergências e cirurgias contam todas.
 */
@Service
public class DisponibilidadeService {
    private static final DateTimeFormatter DATA = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final DateTimeFormatter HORA = DateTimeFormatter.ofPattern("HH:mm");

    private final AgendaRepositorio agenda;

    public DisponibilidadeService(AgendaRepositorio agenda) {
        this.agenda = agenda;
    }

    /**
     * @throws AtendimentoIndisponivelException se houver conflito de horário.
     */
    public void garantirDisponibilidade(Atendimento candidato) {
        // Atendimento cancelado (ou com falta) não ocupa a agenda, então não precisa de verificação.
        if (!candidato.ocupaAgenda()) return;

        if (candidato.getProfissional() != null) {
            conflito(candidato, agenda.atendimentosDoProfissional(candidato.getProfissional().getId(), candidato.getData()))
                    .ifPresent(outro -> {
                        throw new AtendimentoIndisponivelException(Recurso.PROFISSIONAL,
                                "O profissional " + candidato.getProfissional().getNome() + " já possui "
                                        + descrever(outro) + ".");
                    });
        }
        if (candidato.getPaciente() != null) {
            conflito(candidato, agenda.atendimentosDoPaciente(candidato.getPaciente().getId(), candidato.getData()))
                    .ifPresent(outro -> {
                        throw new AtendimentoIndisponivelException(Recurso.PACIENTE,
                                "O paciente " + candidato.getPaciente().getNome() + " já possui "
                                        + descrever(outro) + ".");
                    });
        }
        if (candidato instanceof ProcedimentoCirurgico) {
            ProcedimentoCirurgico cirurgia = (ProcedimentoCirurgico) candidato;
            if (cirurgia.getSalaCirurgica() != null) {
                List<Atendimento> naSala = List.copyOf(
                        agenda.cirurgiasDaSala(cirurgia.getSalaCirurgica().getId(), cirurgia.getData()));
                conflito(candidato, naSala).ifPresent(outro -> {
                    throw new AtendimentoIndisponivelException(Recurso.SALA_CIRURGICA,
                            "A sala " + cirurgia.getSalaCirurgica().getNome() + " já está reservada para "
                                    + descrever(outro) + ".");
                });
            }
        }
    }

    private Optional<Atendimento> conflito(Atendimento candidato, List<? extends Atendimento> existentes) {
        return existentes.stream()
                .filter(Atendimento::ocupaAgenda)
                .filter(outro -> !candidato.mesmoRegistroQue(outro))
                .filter(candidato::conflitaCom)
                .map(outro -> (Atendimento) outro)
                .findFirst();
    }

    private String descrever(Atendimento outro) {
        return outro.getTipoAtendimento().getRotulo() + " em " + outro.getData().format(DATA)
                + ", das " + outro.getHorarioInicio().format(HORA) + " às " + outro.getHorarioFim().format(HORA);
    }
}
