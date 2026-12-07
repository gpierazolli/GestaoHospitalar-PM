package com.hospital.dto;

import com.hospital.enums.StatusInternacao;
import com.hospital.enums.TipoAtendimento;
import com.hospital.model.Consulta;
import com.hospital.model.Internacao;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

public record HistoricoMedico(List<ConsultaRealizada> consultas, List<InternacaoRegistrada> internacoes) {
    public record ConsultaRealizada(Long id, TipoAtendimento tipo, LocalDate data, LocalTime horario,
            String profissional, String motivo, String observacoes) {

        public static ConsultaRealizada de (Consulta consulta) {
            return new ConsultaRealizada(consulta.getId(), consulta.getTipoAtendimento(), consulta.getData(),
                    consulta.getHorario(), consulta.getProfissional().getNome(), consulta.getMotivo(),
                    consulta.getObservacoes());
        }
    }

    public record InternacaoRegistrada(Long id, String quarto, Integer andar, String leito, String profissional,
            LocalDate dataEntrada, LocalDate dataPrevistaAlta, LocalDate dataSaida, StatusInternacao status,
            String motivo, String observacoes) {

        public static InternacaoRegistrada de (Internacao internacao) {
            var quarto = internacao.getQuarto();
            var medico = internacao.getMedicoResponsavel();
            return new InternacaoRegistrada(internacao.getId(), quarto.getNumero(), quarto.getAndar(),
                    internacao.getLeito(), medico == null ? null : medico.getNome(), internacao.getDataEntrada(),
                    internacao.getDataPrevistaAlta(), internacao.getDataSaida(), internacao.getStatus(),
                    internacao.getMotivo(), internacao.getObservacoes());
        }
    }
}
