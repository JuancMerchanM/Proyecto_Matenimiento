package com.taller220.repository;

import com.taller220.domain.EstadoOrden;
import com.taller220.domain.OrdenServicio;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface OrdenServicioRepository extends JpaRepository<OrdenServicio, Long>, JpaSpecificationExecutor<OrdenServicio> {

    Optional<OrdenServicio> findByCodigo(String codigo);

    boolean existsByCodigo(String codigo);

    boolean existsByEquipoId(Long equipoId);

    boolean existsByEquipoIdAndTecnicoId(Long equipoId, Long tecnicoId);

    long countByEstado(EstadoOrden estado);

    long countByCreadoEnBetween(LocalDateTime desde, LocalDateTime hasta);

    List<OrdenServicio> findByFechaEntregaIsNotNull();

    List<OrdenServicio> findTop8ByOrderByCreadoEnDesc();

    List<OrdenServicio> findByTecnicoIdAndEstadoInOrderByPrioridadDescFechaRecepcionAsc(
            Long tecnicoId, List<EstadoOrden> estados);

    @Query("select o.estado, count(o) from OrdenServicio o group by o.estado")
    List<Object[]> contarPorEstado();

    @Query("select coalesce(sum(p.monto), 0) from Pago p where p.fecha between :desde and :hasta")
    BigDecimal sumarPagosEntre(LocalDateTime desde, LocalDateTime hasta);

    @Query("select avg(c.puntuacion) from Calificacion c")
    Double promedioCalificacion();

    @Query("select count(c) from Calificacion c")
    long contarCalificaciones();
}
