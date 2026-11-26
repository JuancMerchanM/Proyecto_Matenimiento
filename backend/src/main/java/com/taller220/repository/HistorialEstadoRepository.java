package com.taller220.repository;

import com.taller220.domain.HistorialEstado;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface HistorialEstadoRepository extends JpaRepository<HistorialEstado, Long> {

    List<HistorialEstado> findByOrdenIdOrderByFechaAsc(Long ordenId);
}
