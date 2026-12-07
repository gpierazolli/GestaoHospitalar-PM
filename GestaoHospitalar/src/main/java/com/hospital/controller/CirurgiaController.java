package com.hospital.controller;

import com.hospital.model.ProcedimentoCirurgico;
import com.hospital.service.CirurgiaService;
import org.springframework.web.bind.annotation.*;
import java.util.Collection;

@RestController
@RequestMapping("/cirurgias")
public class CirurgiaController {
    private final CirurgiaService service;
    public CirurgiaController (CirurgiaService service) {
        this.service = service; 
    }

    @GetMapping 
    public Collection<ProcedimentoCirurgico> listar () {
        return service.listar(); 
    }
    @GetMapping("/{id}") 
    public ProcedimentoCirurgico buscar (@PathVariable("id") Long id) {
        return service.buscar(id); 
    }
    @PostMapping 
    public ProcedimentoCirurgico cadastrar (@RequestBody ProcedimentoCirurgico item) {
        return service.cadastrar(item); 
    }
    @PutMapping("/{id}") 
    public ProcedimentoCirurgico atualizar (@PathVariable("id") Long id, @RequestBody ProcedimentoCirurgico item) {
        return service.atualizar(id, item); 
    }
    @DeleteMapping("/{id}") 
    public void excluir (@PathVariable("id") Long id) {
        service.excluir(id); 
    }
}
