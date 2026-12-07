package com.hospital.service;

import com.hospital.dto.QuartoOcupacao;
import com.hospital.enums.StatusInternacao;
import com.hospital.model.Quarto;
import com.hospital.repository.InternacaoRepository;
import com.hospital.repository.QuartoRepository;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class QuartoService extends PersistenteCrudService<Quarto> {
    private final QuartoRepository quartos;
    private final InternacaoRepository internacoes;

    public QuartoService (QuartoRepository quartos, InternacaoRepository internacoes) {
        super(quartos);
        this.quartos = quartos;
        this.internacoes = internacoes;
    }

    @Override
    protected Long getId (Quarto item) {
        return item.getId();
    }

    @Override
    protected void setId (Quarto item, Long id) {
        item.setId(id);
    }

    @Override
    protected void validar (Quarto item) {
        super.validar(item);
        if (item.getNumero() == null || item.getNumero().isBlank() || item.getNumero().strip().length() > 10
                || item.getTipo() == null || item.getCapacidade() < 1) {
            throw new IllegalArgumentException("Informe número (até 10 caracteres), tipo e capacidade válida.");
        }
        item.setNumero(item.getNumero().strip());
    }

    @Transactional(readOnly = true)
    public List<QuartoOcupacao> listarOcupacoes () {
        Map<Long, Long> ocupados = internacoes.contarOcupacaoPorQuarto(StatusInternacao.ATIVOS).stream()
                .collect(Collectors.toMap(InternacaoRepository.Ocupacao::getQuartoId,
                        InternacaoRepository.Ocupacao::getOcupados));
        return quartos.findAll(Sort.by("numero")).stream()
                .map(quarto -> QuartoOcupacao.de(quarto, ocupados.getOrDefault(quarto.getId(), 0L))).toList();
    }

    @Transactional(readOnly = true)
    public QuartoOcupacao ocupacao (Long id) {
        return QuartoOcupacao.de(buscar(id), contarOcupantes(id));
    }

    @Override
    @Transactional
    public Quarto atualizar (Long id, Quarto item) {
        Quarto atual = bloquear(id);
        validar(item);
        if (item.getCapacidade() < contarOcupantes(id)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "A capacidade não pode ser menor do que o número de leitos ocupados.");
        }
        atual.setNumero(item.getNumero());
        if (item.getAndar() != null) atual.setAndar(item.getAndar());
        atual.setTipo(item.getTipo());
        atual.setCapacidade(item.getCapacidade());
        return atual;
    }

    @Override
    @Transactional
    public void excluir (Long id) {
        Quarto quarto = bloquear(id);
        if (internacoes.existsByQuartoId(id)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Este quarto está vinculado ao histórico de internações.");
        }
        quartos.delete(quarto);
    }

    private long contarOcupantes (Long id) {
        return internacoes.countByQuartoIdAndStatusIn(id, StatusInternacao.ATIVOS);
    }

    private Quarto bloquear (Long id) {
        return quartos.bloquearPorId(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Quarto não encontrado: " + id));
    }
}
