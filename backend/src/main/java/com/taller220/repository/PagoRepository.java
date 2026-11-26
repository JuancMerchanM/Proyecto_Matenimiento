package com.taller220.repository;

import com.taller220.domain.Pago;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PagoRepository extends JpaRepository<Pago, Long> {

    List<Pago> findByOrdenIdOrderByFechaAsc(Long ordenId);
}
