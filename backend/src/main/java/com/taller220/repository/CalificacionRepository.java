package com.taller220.repository;

import com.taller220.domain.Calificacion;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface CalificacionRepository extends JpaRepository<Calificacion, Long> {

    Optional<Calificacion> findByOrdenId(Long ordenId);
}
