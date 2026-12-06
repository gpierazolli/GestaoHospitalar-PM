package com.hospital.service;

import com.hospital.model.AreaCirurgica;
import com.hospital.model.Cirurgiao;
import com.hospital.model.Especialidade;
import com.hospital.model.MedicoEspecialista;
import com.hospital.model.Profissional;
import com.hospital.repository.AreaCirurgicaRepository;
import com.hospital.repository.EspecialidadeRepository;
import com.hospital.repository.ProfissionalRepository;
import com.hospital.util.Textos;
import java.util.LinkedHashSet;
import java.util.Set;
import org.springframework.stereotype.Service;

@Service
public class ProfissionalService extends PersistenteCrudService<Profissional> {
    private final EspecialidadeRepository especialidades;
    private final AreaCirurgicaRepository areas;

    public ProfissionalService(ProfissionalRepository repositorio, EspecialidadeRepository especialidades,
                               AreaCirurgicaRepository areas) {
        super(repositorio);
        this.especialidades = especialidades;
        this.areas = areas;
    }

    @Override 
    protected Long getId(Profissional item) { 
        return item.getId(); 
    }
    @Override 
    protected void setId(Profissional item, Long id) { 
        item.setId(id); 
    }

    @Override
    protected void validar(Profissional item) {
        super.validar(item);
        if (Textos.vazio(item.getNome()) || Textos.vazio(item.getRegistroProfissional())) {
            throw new IllegalArgumentException("Nome e registro profissional são obrigatórios.");
        }
        if (item instanceof MedicoEspecialista && Textos.vazio(((MedicoEspecialista) item).getEspecialidade())) {
            throw new IllegalArgumentException("Informe a especialidade do médico especialista.");
        }
        if (item instanceof Cirurgiao && ((Cirurgiao) item).getAreasCirurgicas().isEmpty()) {
            throw new IllegalArgumentException("Informe ao menos uma área cirúrgica de atuação do cirurgião.");
        }
    }

    @Override
    protected void validarMesmoTipo(Profissional existente, Profissional novo) {
        if (!existente.getClass().equals(novo.getClass())) {
            throw new IllegalArgumentException("Não é possível mudar o tipo do profissional já cadastrado.");
        }
    }

    /** Converte os nomes recebidos pela API nas entidades Especialidade/AreaCirurgica (reaproveitando as existentes). */
    @Override
    protected void preparar(Profissional item) {
        if (item instanceof MedicoEspecialista) {
            MedicoEspecialista especialista = (MedicoEspecialista) item;
            especialista.setEspecialidadeRef(obterEspecialidade(especialista.getEspecialidade()));
        } else if (item instanceof Cirurgiao) {
            Cirurgiao cirurgiao = (Cirurgiao) item;
            Set<AreaCirurgica> resolvidas = new LinkedHashSet<>();
            for (String nome : cirurgiao.getAreasCirurgicas()) {
                resolvidas.add(obterArea(nome));
            }
            cirurgiao.setAreas(resolvidas);
        }
    }

    private Especialidade obterEspecialidade(String nome) {
        String limpo = nome.trim();
        return especialidades.findByNomeIgnoreCase(limpo).orElseGet(() -> especialidades.save(new Especialidade(limpo)));
    }

    private AreaCirurgica obterArea(String nome) {
        String limpo = nome.trim();
        return areas.findByNomeIgnoreCase(limpo).orElseGet(() -> areas.save(new AreaCirurgica(limpo)));
    }
}
