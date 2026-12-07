package com.hospital.model;

import com.hospital.enums.StatusInternacao;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.time.LocalDate;

@Entity
@Table(name = "internacoes", indexes = {
    @Index(name = "idx_internacoes_paciente", columnList = "paciente_id"),
    @Index(name = "idx_internacoes_quarto_status", columnList = "quarto_id,status")
})
public class Internacao {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "paciente_id", nullable = false)
    private Paciente paciente;

    @ManyToOne(optional = false)
    @JoinColumn(name = "quarto_id", nullable = false)
    private Quarto quarto;

    @Column(nullable = false, length = 10)
    private String leito;

    @ManyToOne
    @JoinColumn(name = "medico_responsavel_id")
    private Profissional medicoResponsavel;

    @Column(nullable = false)
    private LocalDate dataEntrada;
    private LocalDate dataPrevistaAlta;
    private LocalDate dataSaida;

    @Column(length = 500)
    private String motivo;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private StatusInternacao status = StatusInternacao.ATIVA;

    @Column(length = 1000)
    private String observacoes;

    public boolean estaAtiva () {
        return status != null && StatusInternacao.ATIVOS.contains(status);
    }
    public Long getId () {
        return id; 
    } 
    public void setId (Long v) {
        id=v; 
    }
    public Paciente getPaciente () {
        return paciente; 
    } 
    public void setPaciente (Paciente v) {
        paciente=v; 
    }
    public Quarto getQuarto () {
        return quarto; 
    } 
    public void setQuarto (Quarto v) {
        quarto=v; 
    }
    public String getLeito () {
        return leito; 
    } 
    public void setLeito (String v) {
        leito=v; 
    }
    public Profissional getMedicoResponsavel () {
        return medicoResponsavel; 
    } 
    public void setMedicoResponsavel (Profissional v) {
        medicoResponsavel=v; 
    }
    public LocalDate getDataEntrada () {
        return dataEntrada; 
    } 
    public void setDataEntrada (LocalDate v) {
        dataEntrada=v; 
    }
    public LocalDate getDataPrevistaAlta () {
        return dataPrevistaAlta;
    }
    public void setDataPrevistaAlta (LocalDate dataPrevistaAlta) {
        this.dataPrevistaAlta = dataPrevistaAlta;
    }
    public LocalDate getDataSaida () {
        return dataSaida; 
    } 
    public void setDataSaida (LocalDate v) {
        dataSaida=v; 
    }
    public String getMotivo () {
        return motivo; 
    } 
    public void setMotivo (String v) {
        motivo=v; 
    }
    public StatusInternacao getStatus () {
        return status; 
    } 
    public void setStatus (StatusInternacao v) {
        status=v; 
    }
    public String getObservacoes () {
        return observacoes; 
    } 
    public void setObservacoes (String v) {
        observacoes=v; 
    }
}
