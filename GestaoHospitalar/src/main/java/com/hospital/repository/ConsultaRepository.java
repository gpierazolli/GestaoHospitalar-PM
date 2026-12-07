package com.hospital.repository;

import com.hospital.enums.StatusConsulta;
import com.hospital.model.Consulta;
import java.time.LocalDate;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ConsultaRepository extends JpaRepository<Consulta, Long> {
    List<Consulta> findByProfissionalIdAndData (Long profissionalId, LocalDate data);

    List<Consulta> findByPacienteIdAndData (Long pacienteId, LocalDate data);

    List<Consulta> findByPacienteIdAndStatusOrderByDataDescHorarioDescIdDesc (Long pacienteId, StatusConsulta status);
}
