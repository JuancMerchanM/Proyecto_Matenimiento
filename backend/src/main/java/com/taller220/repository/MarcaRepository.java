package com.taller220.repository;

import com.taller220.domain.Marca;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface MarcaRepository extends JpaRepository<Marca, Long> {

    List<Marca> findByActivoTrueOrderByNombreAsc();
}
