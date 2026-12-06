package com.hospital.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.hospital.util.Textos;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Transient;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Entity
@DiscriminatorValue("CIRURGIAO")
public class Cirurgiao extends Profissional {
    public Cirurgiao() {}

    /** Áreas cirúrgicas em que o cirurgião atua (tabela areas_cirurgicas + tabela de ligação). */
    @ManyToMany(fetch = FetchType.EAGER)
    @JoinTable(name = "cirurgiao_areas_cirurgicas",
            joinColumns = @JoinColumn(name = "cirurgiao_id"),
            inverseJoinColumns = @JoinColumn(name = "area_cirurgica_id"))
    @JsonIgnore
    private Set<AreaCirurgica> areas = new LinkedHashSet<>();

    /** Nomes recebidos pela API; o service os converte em AreaCirurgica antes de salvar. */
    @Transient
    @JsonIgnore
    private List<String> areasPendentes = new ArrayList<>();

    @OneToMany(mappedBy = "cirurgiao")
    @JsonIgnore
    private List<ProcedimentoCirurgico> procedimentos = new ArrayList<>();

    public List<ProcedimentoCirurgico> getProcedimentos() { 
        return procedimentos; 
    }
    public void setProcedimentos(List<ProcedimentoCirurgico> procedimentos) {
        this.procedimentos = procedimentos == null ? new ArrayList<>() : procedimentos;
    }
    public void registrarProcedimento(ProcedimentoCirurgico procedimento) {
        if (procedimento == null) throw new IllegalArgumentException("Procedimento obrigatório.");
        procedimento.setCirurgiao(this);
        procedimentos.add(procedimento);
    }

    public Set<AreaCirurgica> getAreas() {
        return areas;
    }
    public void setAreas(Set<AreaCirurgica> areas) {
        this.areas = areas == null ? new LinkedHashSet<>() : areas;
        this.areasPendentes = new ArrayList<>();
    }

    /** Nomes das áreas de atuação (JSON: areasCirurgicas). */
    public List<String> getAreasCirurgicas() {
        if (!areas.isEmpty()) {
            return areas.stream().map(AreaCirurgica::getNome).collect(Collectors.toList());
        }
        return new ArrayList<>(areasPendentes);
    }
    public void setAreasCirurgicas(List<String> nomes) {
        this.areasPendentes = new ArrayList<>();
        if (nomes != null) nomes.forEach(this::adicionarAreaPendente);
    }

    /** Compatibilidade com o contrato antigo (uma única área): devolve a primeira. */
    public String getAreaCirurgica(){ 
        List<String> nomes = getAreasCirurgicas();
        return nomes.isEmpty() ? null : nomes.get(0);
    }
    public void setAreaCirurgica(String areaCirurgica){ 
        adicionarAreaPendente(areaCirurgica);
    }

    private void adicionarAreaPendente(String nome) {
        if (Textos.vazio(nome)) return;
        boolean jaExiste = areasPendentes.stream().anyMatch(a -> Textos.igual(a, nome));
        if (!jaExiste) areasPendentes.add(nome.trim());
    }

    public boolean habilitadoPara(String area) {
        return !Textos.vazio(area) && getAreasCirurgicas().stream().anyMatch(a -> Textos.igual(a, area));
    }

    @Override
    public boolean atende(String especialidade) {
        return habilitadoPara(especialidade);
    }
}
