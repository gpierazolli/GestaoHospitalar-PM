package com.hospital.controller;

import com.hospital.model.AreaCirurgica;
import com.hospital.model.Especialidade;
import com.hospital.model.SalaCirurgica;
import com.hospital.service.CatalogoService;
import java.util.List;
import org.springframework.web.bind.annotation.*;

@RestController
public class CatalogoController {
    private final CatalogoService service;
    public CatalogoController(CatalogoService service) { 
        this.service = service; 
    }

    @GetMapping("/especialidades")
    public List<Especialidade> especialidades() { 
        return service.listarEspecialidades(); 
    }
    @GetMapping("/areas-cirurgicas")
    public List<AreaCirurgica> areasCirurgicas() { 
        return service.listarAreasCirurgicas(); 
    }
    @GetMapping("/salas-cirurgicas")
    public List<SalaCirurgica> salas() { 
        return service.listarSalas(); 
    }
    @PostMapping("/salas-cirurgicas")
    public SalaCirurgica cadastrarSala(@RequestBody SalaCirurgica sala) { 
        return service.cadastrarSala(sala); 
    }
}
