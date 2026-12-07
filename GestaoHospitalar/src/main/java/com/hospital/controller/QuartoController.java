package com.hospital.controller;

import com.hospital.dto.QuartoOcupacao;
import com.hospital.model.Quarto;
import com.hospital.service.QuartoService;
import java.util.List;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/quartos")
public class QuartoController {
    private final QuartoService service;

    public QuartoController (QuartoService service) {
        this.service = service;
    }

    @GetMapping
    public List<QuartoOcupacao> listar () {
        return service.listarOcupacoes();
    }

    @GetMapping("/disponiveis")
    public List<QuartoOcupacao> disponiveis () {
        return service.listarOcupacoes().stream().filter(QuartoOcupacao::disponivel).toList();
    }

    @GetMapping("/{id}")
    public QuartoOcupacao buscar (@PathVariable("id") Long id) {
        return service.ocupacao(id);
    }

    @PostMapping
    public QuartoOcupacao cadastrar (@RequestBody Quarto item) {
        return QuartoOcupacao.de(service.cadastrar(item), 0);
    }

    @PutMapping("/{id}")
    public QuartoOcupacao atualizar (@PathVariable("id") Long id, @RequestBody Quarto item) {
        service.atualizar(id, item);
        return service.ocupacao(id);
    }

    @DeleteMapping("/{id}")
    public void excluir (@PathVariable("id") Long id) {
        service.excluir(id);
    }
}
