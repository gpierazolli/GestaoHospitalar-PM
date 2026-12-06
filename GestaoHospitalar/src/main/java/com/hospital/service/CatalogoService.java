package com.hospital.service;

import com.hospital.model.AreaCirurgica;
import com.hospital.model.Especialidade;
import com.hospital.model.SalaCirurgica;
import com.hospital.repository.AreaCirurgicaRepository;
import com.hospital.repository.EspecialidadeRepository;
import com.hospital.repository.SalaCirurgicaRepository;
import com.hospital.util.Textos;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Listas de apoio usadas pelas telas (especialidades, áreas cirúrgicas e salas). */
@Service
public class CatalogoService {
    private final EspecialidadeRepository especialidades;
    private final AreaCirurgicaRepository areas;
    private final SalaCirurgicaRepository salas;

    public CatalogoService(EspecialidadeRepository especialidades, AreaCirurgicaRepository areas,
                           SalaCirurgicaRepository salas) {
        this.especialidades = especialidades;
        this.areas = areas;
        this.salas = salas;
    }

    @Transactional(readOnly = true)
    public List<Especialidade> listarEspecialidades() {
        return especialidades.findAll();
    }

    @Transactional(readOnly = true)
    public List<AreaCirurgica> listarAreasCirurgicas() {
        return areas.findAll();
    }

    @Transactional(readOnly = true)
    public List<SalaCirurgica> listarSalas() {
        return salas.findAll();
    }

    @Transactional
    public SalaCirurgica cadastrarSala(SalaCirurgica sala) {
        if (sala == null || Textos.vazio(sala.getNome())) {
            throw new IllegalArgumentException("O nome da sala é obrigatório.");
        }
        String nome = sala.getNome().trim();
        return salas.findByNomeIgnoreCase(nome).orElseGet(() -> salas.save(new SalaCirurgica(nome)));
    }
}
