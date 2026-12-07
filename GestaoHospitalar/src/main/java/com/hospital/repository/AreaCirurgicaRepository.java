package com.hospital.repository;

import com.hospital.model.AreaCirurgica;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AreaCirurgicaRepository extends JpaRepository<AreaCirurgica, Long> {
    Optional<AreaCirurgica> findByNomeIgnoreCase (String nome);
}
