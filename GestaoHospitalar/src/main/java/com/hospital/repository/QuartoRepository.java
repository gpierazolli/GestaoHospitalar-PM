package com.hospital.repository;

import com.hospital.model.Quarto;
import jakarta.persistence.LockModeType;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface QuartoRepository extends JpaRepository<Quarto, Long> {
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select q from Quarto q where q.id = :id")
    Optional<Quarto> bloquearPorId (@Param("id") Long id);

    @Query("select q.capacidade from Quarto q where q.id = :id")
    int capacidadeAtual (@Param("id") Long id);
}
