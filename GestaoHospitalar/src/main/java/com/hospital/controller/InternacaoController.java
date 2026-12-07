package com.hospital.controller;

import com.hospital.model.Internacao;
import com.hospital.service.InternacaoService;
import java.time.LocalDate;
import java.util.List;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/internacoes")
public class InternacaoController {
    private final InternacaoService service;

    public InternacaoController (InternacaoService service) {
        this.service = service;
    }

    @GetMapping
    public List<Internacao> listar () {
        return service.listar();
    }

    @GetMapping("/{id}")
    public Internacao buscar (@PathVariable("id") Long id) {
        return service.buscar(id);
    }

    @PostMapping
    public Internacao cadastrar (@RequestBody Internacao item) {
        return service.cadastrar(item);
    }

    @PutMapping("/{id}")
    public Internacao atualizar (@PathVariable("id") Long id, @RequestBody Internacao item) {
        return service.atualizar(id, item);
    }

    @PatchMapping("/{id}/alta")
    public Internacao registrarAlta (@PathVariable("id") Long id, @RequestBody(required = false) Alta alta) {
        return service.registrarAlta(id, alta == null ? null : alta.dataSaida());
    }

    @DeleteMapping("/{id}")
    public void excluir (@PathVariable("id") Long id) {
        service.excluir(id);
    }

    public record Alta(LocalDate dataSaida) {}
}
