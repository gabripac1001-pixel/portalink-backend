package com.portalink.psicologo;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface PsicologoRepository extends JpaRepository<Psicologo, Long> {

    Optional<Psicologo> findByUsuarioCodigo(String codigo);

    Optional<Psicologo> findFirstByOrderByIdAsc();
}
