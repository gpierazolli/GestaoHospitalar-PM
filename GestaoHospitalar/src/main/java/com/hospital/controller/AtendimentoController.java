package com.hospital.controller;

import com.hospital.criterio.CriteriosAtendimento;
import com.hospital.dto.AtendimentoResumo;
import com.hospital.service.AtendimentoService;
import java.util.List;
import java.util.stream.Collectors;
import org.springframework.web.bind.annotation.*;

/** Busca unificada de atendimentos (consultas, emergências e cirurgias) com filtros opcionais. */
@RestController
@RequestMapping("/atendimentos")
public class AtendimentoController {
    private final AtendimentoService service;
    public AtendimentoController(AtendimentoService service) { 
        this.service = service; 
    }

    /** Ex.: /atendimentos?pacienteId=1&situacao=CANCELADO&tipo=EMERGENCIA */
    @GetMapping
    public List<AtendimentoResumo> listar(@RequestParam(name = "pacienteId", required = false) Long pacienteId,
                                          @RequestParam(name = "profissionalId", required = false) Long profissionalId,
                                          @RequestParam(name = "situacao", required = false) String situacao,
                                          @RequestParam(name = "tipo", required = false) String tipo) {
        return service.buscar(CriteriosAtendimento.deParametros(pacienteId, profissionalId, situacao, tipo))
                .stream().map(AtendimentoResumo::de).collect(Collectors.toList());
    }

    /** Emergências da mais grave para a menos grave (ordem=crescente inverte). */
    @GetMapping("/emergencias")
    public List<AtendimentoResumo> emergencias(@RequestParam(name = "pacienteId", required = false) Long pacienteId,
                                               @RequestParam(name = "profissionalId", required = false) Long profissionalId,
                                               @RequestParam(name = "situacao", required = false) String situacao,
                                               @RequestParam(name = "ordem", required = false) String ordem) {
        var comparator = "crescente".equalsIgnoreCase(ordem)
                ? CriteriosAtendimento.porPrioridadeCrescente()
                : CriteriosAtendimento.porPrioridade();
        return service.buscarEmergencias(CriteriosAtendimento.deParametros(pacienteId, profissionalId, situacao, null), comparator)
                .stream().map(AtendimentoResumo::de).collect(Collectors.toList());
    }
}
