package com.taller220.service;

import com.taller220.domain.EstadoOrden;
import com.taller220.domain.OrdenServicio;
import com.taller220.repository.OrdenServicioRepository;
import com.taller220.repository.RepuestoRepository;
import com.taller220.repository.UsuarioRepository;
import com.taller220.domain.Rol;
import com.taller220.web.dto.OrdenResumenDto;
import com.taller220.web.dto.ResumenDto;
import com.taller220.web.mapper.DtoMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class ReporteService {

    private final OrdenServicioRepository ordenRepository;
    private final RepuestoRepository repuestoRepository;
    private final UsuarioRepository usuarioRepository;

    public ReporteService(OrdenServicioRepository ordenRepository,
                          RepuestoRepository repuestoRepository,
                          UsuarioRepository usuarioRepository) {
        this.ordenRepository = ordenRepository;
        this.repuestoRepository = repuestoRepository;
        this.usuarioRepository = usuarioRepository;
    }

    @Transactional(readOnly = true)
    public ResumenDto resumen() {
        LocalDateTime inicioMes = LocalDate.now().withDayOfMonth(1).atStartOfDay();
        LocalDateTime ahora = LocalDateTime.now();

        Map<String, Long> porEstado = new LinkedHashMap<>();
        for (EstadoOrden estado : EstadoOrden.values()) {
            porEstado.put(estado.name(), 0L);
        }
        for (Object[] fila : ordenRepository.contarPorEstado()) {
            porEstado.put(((EstadoOrden) fila[0]).name(), (Long) fila[1]);
        }

        long abiertas = porEstado.entrySet().stream()
                .filter(e -> !esFinal(e.getKey()))
                .mapToLong(Map.Entry::getValue)
                .sum();

        Double promedio = ordenRepository.promedioCalificacion();
        Double satisfaccion = promedio == null ? null
                : BigDecimal.valueOf(promedio).setScale(1, RoundingMode.HALF_UP).doubleValue();

        List<OrdenServicio> entregadas = ordenRepository.findByFechaEntregaIsNotNull();
        double tiempoMedio = entregadas.stream()
                .filter(o -> o.getFechaEntrega() != null && o.getFechaRecepcion() != null)
                .mapToLong(o -> Duration.between(o.getFechaRecepcion(), o.getFechaEntrega()).toMinutes())
                .average()
                .orElse(0) / 60.0;
        double tiempoRedondeado = BigDecimal.valueOf(tiempoMedio)
                .setScale(1, RoundingMode.HALF_UP).doubleValue();

        List<OrdenResumenDto> recientes = ordenRepository.findTop8ByOrderByCreadoEnDesc().stream()
                .map(DtoMapper::ordenResumen).toList();

        return new ResumenDto(
                abiertas,
                ordenRepository.countByCreadoEnBetween(inicioMes, ahora),
                usuarioRepository.countByRol(Rol.CLIENTE),
                usuarioRepository.countByRol(Rol.TECNICO),
                ordenRepository.sumarPagosEntre(inicioMes, ahora),
                tiempoRedondeado,
                satisfaccion,
                ordenRepository.contarCalificaciones(),
                porEstado,
                repuestoRepository.findStockBajo().stream().map(DtoMapper::repuesto).toList(),
                recientes
        );
    }

    private boolean esFinal(String estado) {
        return estado.equals("CERRADO") || estado.equals("RECHAZADO") || estado.equals("CANCELADO");
    }
}
