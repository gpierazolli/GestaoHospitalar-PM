package com.hospital.service;

import com.hospital.model.Paciente;
import com.hospital.repository.PacienteRepository;
import org.springframework.stereotype.Service;

@Service
public class PacienteService extends PersistenteCrudService<Paciente> {
    public PacienteService (PacienteRepository repositorio) {
        super(repositorio);
    }

    @Override 
    protected Long getId (Paciente item) {
        return item.getId(); 
    }
    @Override 
    protected void setId (Paciente item, Long id) {
        item.setId(id); 
    }
    @Override
    protected void validar (Paciente item) {
        super.validar(item);
        if (item.getNome() == null || item.getNome().isBlank()) {
            throw new IllegalArgumentException("O nome do paciente é obrigatório.");
        }
    }
}
