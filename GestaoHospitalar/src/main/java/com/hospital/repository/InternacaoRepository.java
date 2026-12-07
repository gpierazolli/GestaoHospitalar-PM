package com.hospital.repository;

import com.hospital.enums.StatusInternacao;
import com.hospital.model.Internacao;
import jakarta.persistence.LockModeType;
import java.time.LocalDate;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface InternacaoRepository extends JpaRepository<Internacao, Long> {
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select i from Internacao i where i.id = :id")
    Optional<Internacao> bloquearPorId (@Param("id") Long id);

    List<Internacao> findByPacienteId (Long pacienteId);

    List<Internacao> findByPacienteIdOrderByDataEntradaDescIdDesc (Long pacienteId);

    List<Internacao> findByQuartoIdAndStatusIn (Long quartoId, Collection<StatusInternacao> status);

    long countByQuartoIdAndStatusIn (Long quartoId, Collection<StatusInternacao> status);

    long countByStatusIn (Collection<StatusInternacao> status);

    long countByStatus (StatusInternacao status);

    long countByDataEntrada (LocalDate dataEntrada);

    boolean existsByQuartoId (Long quartoId);

    @Query("""
            select i.quarto.id as quartoId, count(i) as ocupados
            from Internacao i where i.status in :status group by i.quarto.id
            """)
    List<Ocupacao> contarOcupacaoPorQuarto (@Param("status") Collection<StatusInternacao> status);

    interface Ocupacao {
        Long getQuartoId ();
        long getOcupados ();
    }
}
