package com.hospital.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.hospital.enums.SituacaoAtendimento;
import com.hospital.enums.StatusCirurgia;
import com.hospital.enums.TipoAtendimento;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.time.LocalDate;
import java.time.LocalTime;

@Entity
@Table(name = "procedimentos_cirurgicos")
public class ProcedimentoCirurgico implements Atendimento {
    public static final int DURACAO_PADRAO_MINUTOS = 120;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(length = 500)
    private String descricao;

    @Column(name = "tipo_cirurgia", length = 120)
    private String tipoCirurgia;

    /** Área cirúrgica exigida pelo procedimento; o cirurgião precisa estar habilitado nela. */
    @Column(name = "area_cirurgica", length = 80)
    private String areaCirurgica;

    @Column(name = "observacoes_pre_operatorias", length = 1000)
    private String observacoesPreOperatorias;

    @Column(name = "observacoes_pos_operatorias", length = 1000)
    private String observacoesPosOperatorias;

    @ManyToOne
    @JoinColumn(name = "paciente_id", nullable = false)
    private Paciente paciente;

    @ManyToOne
    @JoinColumn(name = "cirurgiao_id", nullable = false)
    private Cirurgiao cirurgiao;

    @ManyToOne
    @JoinColumn(name = "sala_cirurgica_id", nullable = false)
    private SalaCirurgica salaCirurgica;

    @Column(name = "data_prevista", nullable = false)
    private LocalDate dataPrevista;

    @Column(name = "horario_previsto", nullable = false)
    private LocalTime horarioPrevisto;

    @Column(name = "duracao_minutos", nullable = false)
    private int duracaoMinutos = DURACAO_PADRAO_MINUTOS;

    @Column(name = "data_real")
    private LocalDate dataReal;

    @Column(name = "horario_real")
    private LocalTime horarioReal;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private StatusCirurgia status = StatusCirurgia.AGENDADO;

    public boolean iniciar() {
        if (status != StatusCirurgia.AGENDADO) return false;
        status = StatusCirurgia.EM_ANDAMENTO;
        dataReal = LocalDate.now();
        horarioReal = LocalTime.now();
        return true;
    }

    public boolean cancelar() {
        if (status == StatusCirurgia.CONCLUIDO || status == StatusCirurgia.CANCELADO) return false;
        status = StatusCirurgia.CANCELADO;
        return true;
    }

    public boolean concluir() {
        if (status != StatusCirurgia.EM_ANDAMENTO) {
            return false;
        }
        status = StatusCirurgia.CONCLUIDO;
        return true;
    }

    // ---- contrato Atendimento ----
    @Override
    @JsonIgnore
    public Profissional getProfissional() {
        return cirurgiao;
    }

    @Override
    public LocalDate getData() {
        return dataPrevista;
    }

    @Override
    public LocalTime getHorarioInicio() {
        return horarioPrevisto;
    }

    @Override
    public LocalTime getHorarioFim() {
        return horarioPrevisto == null ? null : horarioPrevisto.plusMinutes(duracaoMinutos);
    }

    @Override
    public SituacaoAtendimento getSituacao() {
        return status == null ? null : status.toSituacao();
    }

    @Override
    public TipoAtendimento getTipoAtendimento() {
        return TipoAtendimento.CIRURGIA;
    }

    @Override
    public Long getId(){ 
        return id; 
    }
    public void setId(Long id){ 
        this.id = id; 
    }
    public String getDescricao(){ 
        return descricao; 
    }
    public void setDescricao(String descricao){ 
        this.descricao = descricao; 
    }
    public String getTipoCirurgia(){ 
        return tipoCirurgia; 
    }
    public void setTipoCirurgia(String tipoCirurgia){ 
        this.tipoCirurgia = tipoCirurgia; 
    }
    public String getAreaCirurgica(){ 
        return areaCirurgica; 
    }
    public void setAreaCirurgica(String areaCirurgica){ 
        this.areaCirurgica = areaCirurgica; 
    }
    public String getObservacoesPreOperatorias(){ 
        return observacoesPreOperatorias; 
    }
    public void setObservacoesPreOperatorias(String observacoesPreOperatorias){ 
        this.observacoesPreOperatorias = observacoesPreOperatorias; 
    }
    public String getObservacoesPosOperatorias(){ 
        return observacoesPosOperatorias; 
    }
    public void setObservacoesPosOperatorias(String observacoesPosOperatorias){ 
        this.observacoesPosOperatorias = observacoesPosOperatorias; 
    }
    @Override
    public Paciente getPaciente(){ 
        return paciente; 
    }
    public void setPaciente(Paciente paciente){ 
        this.paciente = paciente; 
    }
    public Cirurgiao getCirurgiao(){ 
        return cirurgiao; 
    }
    public void setCirurgiao(Cirurgiao cirurgiao){ 
        this.cirurgiao = cirurgiao; 
    }
    public SalaCirurgica getSalaCirurgica() {
        return salaCirurgica;
    }
    public void setSalaCirurgica(SalaCirurgica salaCirurgica) {
        this.salaCirurgica = salaCirurgica;
    }
    public LocalDate getDataPrevista(){ 
        return dataPrevista; 
    }
    public void setDataPrevista(LocalDate dataPrevista){ 
        this.dataPrevista = dataPrevista; 
    }
    public LocalTime getHorarioPrevisto(){ 
        return horarioPrevisto; 
    }
    public void setHorarioPrevisto(LocalTime horarioPrevisto){ 
        this.horarioPrevisto = horarioPrevisto; 
    }
    public int getDuracaoMinutos() {
        return duracaoMinutos;
    }
    public void setDuracaoMinutos(int duracaoMinutos) {
        this.duracaoMinutos = duracaoMinutos;
    }
    public LocalDate getDataReal(){ 
        return dataReal; 
    }
    public void setDataReal(LocalDate dataReal){ 
        this.dataReal = dataReal; 
    }
    public LocalTime getHorarioReal(){
        return horarioReal; 
    }
    public void setHorarioReal(LocalTime horarioReal){ 
        this.horarioReal = horarioReal; 
    }
    public StatusCirurgia getStatus(){ 
        return status; 
    }
    public void setStatus(StatusCirurgia status){ 
        this.status = status; 
    }
}
