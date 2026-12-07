package com.hospital.controller;

import com.hospital.dto.Indicadores;
import com.hospital.service.IndicadoresService;
import java.time.LocalDate;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/indicadores")
public class IndicadoresController {
    private final IndicadoresService service;

    public IndicadoresController (IndicadoresService service) {
        this.service = service;
    }

    @GetMapping
    public Indicadores consultar (
            @RequestParam(name = "inicio", required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate inicio,
            @RequestParam(name = "fim", required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fim) {
        return service.consultar(inicio, fim);
    }
}
