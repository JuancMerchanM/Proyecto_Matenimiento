package com.taller220.repository;

import com.taller220.domain.TipoEquipo;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface TipoEquipoRepository extends JpaRepository<TipoEquipo, Long> {

    List<TipoEquipo> findByActivoTrueOrderByNombreAsc();
}
