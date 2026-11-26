package com.taller220.repository;

import com.taller220.domain.Equipo;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.List;
import java.util.Optional;

public interface EquipoRepository extends JpaRepository<Equipo, Long>, JpaSpecificationExecutor<Equipo> {

    List<Equipo> findByClienteIdAndActivoTrueOrderByCreadoEnDesc(Long clienteId);

    Optional<Equipo> findByIdAndClienteId(Long id, Long clienteId);

    boolean existsByClienteIdAndNumeroSerieIgnoreCase(Long clienteId, String numeroSerie);

    long countByClienteIdAndActivoTrue(Long clienteId);

    boolean existsByTipoEquipoId(Long tipoEquipoId);

    boolean existsByMarcaId(Long marcaId);
}
