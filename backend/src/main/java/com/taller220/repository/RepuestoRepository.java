package com.taller220.repository;

import com.taller220.domain.Repuesto;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface RepuestoRepository extends JpaRepository<Repuesto, Long> {

    List<Repuesto> findByActivoTrueOrderByNombreAsc();

    boolean existsBySkuIgnoreCase(String sku);

    @Query("select r from Repuesto r where r.activo = true and r.stock <= r.stockMinimo order by r.stock asc")
    List<Repuesto> findStockBajo();

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select r from Repuesto r where r.id = :id")
    Optional<Repuesto> findByIdForUpdate(@Param("id") Long id);

    boolean existsBySkuIgnoreCaseAndIdNot(String sku, Long id);
}
