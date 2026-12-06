package com.hospital.model;

import com.hospital.enums.SituacaoAtendimento;
import com.hospital.enums.StatusConsulta;
import java.time.LocalDate;
import java.time.LocalTime;
import com.fasterxml.jackson.annotation.JsonTypeInfo;
import com.fasterxml.jackson.annotation.JsonSubTypes;
import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorColumn;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Inheritance;
import jakarta.persistence.InheritanceType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "consultas")
@Inheritance(strategy = InheritanceType.SINGLE_TABLE)
@DiscriminatorColumn(name = "tipo_consulta", length = 20)
@JsonTypeInfo(use = JsonTypeInfo.Id.NAME, include = JsonTypeInfo.As.PROPERTY, property = "tipo")
@JsonSubTypes({
    @JsonSubTypes.Type(value = ConsultaRotina.class, name = "rotina"),
    @JsonSubTypes.Type(value = ConsultaEspecializada.class, name = "especializada"),
    @JsonSubTypes.Type(value = AtendimentoEmergencia.class, name = "emergencia")
})
public abstract class Consulta implements Atendimento {
    public static final int DURACAO_PADRAO_MINUTOS = 30;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    protected Long id;

    @Column(name = "data_consulta", nullable = false)
    protected LocalDate data;

    @Column(name = "horario_consulta", nullable = false)
    protected LocalTime horario;

    @Column(name = "duracao_minutos", nullable = false)
    protected int duracaoMinutos = DURACAO_PADRAO_MINUTOS;

    @ManyToOne
    @JoinColumn(name = "paciente_id", nullable = false)
    protected Paciente paciente;

    @ManyToOne
    @JoinColumn(name = "profissional_id", nullable = false)
    protected Profissional profissional;

    @Column(length = 500)
    protected String motivo;

    @Column(length = 1000)
    protected String observacoes;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    protected StatusConsulta status = StatusConsulta.AGENDADA;

    public Consulta(){}

    public abstract boolean validarAtendimento();

    /** O profissional informado serve para este tipo de atendimento? (polimorfismo por subclasse) */
    public boolean profissionalCompativel() {
        return profissional != null;
    }

    public String mensagemIncompatibilidade() {
        return "Profissional incompatível com o atendimento solicitado.";
    }

    /** Valida dados obrigatórios específicos do tipo; lança IllegalArgumentException se faltar algo. */
    public void validarDadosEspecificos() {
    }

    @Override
    public LocalTime getHorarioInicio() {
        return horario;
    }

    @Override
    public LocalTime getHorarioFim() {
        return horario == null ? null : horario.plusMinutes(duracaoMinutos);
    }

    @Override
    public SituacaoAtendimento getSituacao() {
        return status == null ? null : status.toSituacao();
    }

    @Override
    public Long getId(){ 
        return id; 
    }
    public void setId(Long id){ 
        this.id = id;
    }
    @Override
    public LocalDate getData(){ 
        return data; 
    }
    public void setData(LocalDate data){ 
        this.data = data;
    }
    public LocalTime getHorario(){ 
        return horario; 
    }
    public void setHorario(LocalTime horario){ 
        this.horario = horario; 
    }
    public int getDuracaoMinutos() {
        return duracaoMinutos;
    }
    public void setDuracaoMinutos(int duracaoMinutos) {
        this.duracaoMinutos = duracaoMinutos;
    }
    @Override
    public Paciente getPaciente(){ 
        return paciente; 
    }
    public void setPaciente(Paciente paciente){ 
        this.paciente = paciente;
    }
    @Override
    public Profissional getProfissional(){ 
        return profissional; 
    }
    public void setProfissional(Profissional profissional){ 
        this.profissional = profissional;
    }
    public String getMotivo(){ 
        return motivo; 
    }
    public void setMotivo(String motivo){ 
        this.motivo = motivo;
    }
    public String getObservacoes(){ 
        return observacoes; 
    }
    public void setObservacoes(String observacoes){ 
        this.observacoes = observacoes;
    }
    public StatusConsulta getStatus(){ 
        return status; 
    }
    public void setStatus(StatusConsulta status){ 
        this.status = status;
    }
}
