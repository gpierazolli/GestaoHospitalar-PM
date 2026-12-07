package com.hospital.repository;

import com.hospital.model.ProcedimentoCirurgico;
import java.time.LocalDate;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProcedimentoCirurgicoRepository extends JpaRepository<ProcedimentoCirurgico, Long> {
    List<ProcedimentoCirurgico> findByCirurgiaoIdAndDataPrevista (Long cirurgiaoId, LocalDate data);

    List<ProcedimentoCirurgico> findByPacienteIdAndDataPrevista (Long pacienteId, LocalDate data);

    List<ProcedimentoCirurgico> findBySalaCirurgicaIdAndDataPrevista (Long salaId, LocalDate data);
}
