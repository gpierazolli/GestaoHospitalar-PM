package com.hospital.controller;

import com.hospital.criterio.CriteriosAtendimento;
import com.hospital.model.Consulta;
import com.hospital.service.AtendimentoService;
import com.hospital.service.ConsultaService;
import org.springframework.web.bind.annotation.*;
import java.util.Collection;

@RestController
@RequestMapping("/consultas")
public class ConsultaController {
    private final ConsultaService service;
    private final AtendimentoService atendimentos;
    public ConsultaController(ConsultaService service, AtendimentoService atendimentos) { 
        this.service = service; 
        this.atendimentos = atendimentos;
    }

    /** Sem parâmetros lista tudo; aceita filtros opcionais por paciente, profissional e situação. */
    @GetMapping 
    public Collection<Consulta> listar(@RequestParam(name = "pacienteId", required = false) Long pacienteId,
                                       @RequestParam(name = "profissionalId", required = false) Long profissionalId,
                                       @RequestParam(name = "situacao", required = false) String situacao) { 
        return atendimentos.buscarConsultas(CriteriosAtendimento.deParametros(pacienteId, profissionalId, situacao, null));
    }
    @GetMapping("/{id}") 
    public Consulta buscar(@PathVariable("id") Long id) { 
        return service.buscar(id); 
    }
    @PostMapping 
    public Consulta cadastrar(@RequestBody Consulta item) { 
        return service.cadastrar(item); 
    }
    @PutMapping("/{id}") 
    public Consulta atualizar(@PathVariable("id") Long id, @RequestBody Consulta item) { 
        return service.atualizar(id, item); 
    }
    @DeleteMapping("/{id}") 
    public void excluir(@PathVariable("id") Long id) { 
        service.excluir(id); 
    }
}
