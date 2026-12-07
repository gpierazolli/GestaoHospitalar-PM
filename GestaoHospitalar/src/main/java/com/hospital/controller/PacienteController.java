package com.hospital.controller;

import com.hospital.dto.HistoricoMedico;
import com.hospital.model.Paciente;
import com.hospital.service.PacienteService;
import org.springframework.web.bind.annotation.*;
import java.util.Collection;

@RestController
@RequestMapping("/pacientes")
public class PacienteController {
    private final PacienteService service;

    public PacienteController (PacienteService service) {
        this.service = service; 
    }

    @GetMapping 
    public Collection<Paciente> listar () {
        return service.listar(); 
    }

    @GetMapping
    ("/{id}") 
    public Paciente buscar (@PathVariable Long id) {
        return service.buscar(id); 
    }

    @GetMapping("/{id}/historico")
    public HistoricoMedico consultarHistorico (@PathVariable("id") Long id) {
        return service.consultarHistorico(id);
    }

    @PostMapping 
    public Paciente cadastrar (@RequestBody Paciente item) {
        return service.cadastrar(item); 
    }

    @PutMapping("/{id}")
    public Paciente atualizar (@PathVariable Long id, @RequestBody Paciente item) {
        return service.atualizar(id, item); 
    }
    @DeleteMapping("/{id}")
    public void excluir (@PathVariable Long id) {
        service.excluir(id); 
    }
}
