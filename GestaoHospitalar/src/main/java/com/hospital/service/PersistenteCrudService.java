package com.hospital.service;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.http.HttpStatus;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

/**
 * CRUD persistido em banco (via Spring Data). Mantém os mesmos métodos do antigo CrudService em memória.
 */
public abstract class PersistenteCrudService<T> {
    protected final JpaRepository<T, Long> repositorio;

    protected PersistenteCrudService(JpaRepository<T, Long> repositorio) {
        this.repositorio = repositorio;
    }

    protected abstract Long getId(T item);
    protected abstract void setId(T item, Long id);

    protected void validar(T item) {
        if (item == null) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Corpo da requisição obrigatório.");
    }

    /** Gancho executado depois de validar e antes de salvar (ex.: resolver relacionamentos). */
    protected void preparar(T item) {
    }

    @Transactional(readOnly = true)
    public List<T> listar() {
        return repositorio.findAll();
    }

    @Transactional(readOnly = true)
    public T buscar(Long id) {
        return repositorio.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Registro não encontrado: " + id));
    }

    @Transactional
    public T cadastrar(T item) {
        validar(item);
        setId(item, null);
        preparar(item);
        return repositorio.save(item);
    }

    @Transactional
    public T atualizar(Long id, T item) {
        T existente = buscar(id);
        validar(item);
        validarMesmoTipo(existente, item);
        setId(item, id);
        preparar(item);
        return repositorio.save(item);
    }

    @Transactional
    public void excluir(Long id) {
        buscar(id);
        repositorio.deleteById(id);
    }

    protected void validarMesmoTipo(T existente, T novo) {
    }
}
