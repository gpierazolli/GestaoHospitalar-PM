package com.hospital.repository;

import com.hospital.model.SalaCirurgica;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SalaCirurgicaRepository extends JpaRepository<SalaCirurgica, Long> {
    Optional<SalaCirurgica> findByNomeIgnoreCase (String nome);
}
