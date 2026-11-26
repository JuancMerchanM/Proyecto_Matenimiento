package com.taller220.service;

import com.taller220.domain.Calificacion;
import com.taller220.domain.DetalleRepuesto;
import com.taller220.domain.Equipo;
import com.taller220.domain.EstadoOrden;
import com.taller220.domain.HistorialEstado;
import com.taller220.domain.OrdenServicio;
import com.taller220.domain.Pago;
import com.taller220.domain.Repuesto;
import com.taller220.domain.Rol;
import com.taller220.domain.Usuario;
import com.taller220.exception.ApiException;
import com.taller220.repository.EquipoRepository;
import com.taller220.repository.OrdenServicioRepository;
import com.taller220.repository.RepuestoRepository;
import com.taller220.repository.UsuarioRepository;
import com.taller220.security.CurrentUserService;
import com.taller220.web.dto.AsignacionRequest;
import com.taller220.web.dto.CalificacionRequest;
import com.taller220.web.dto.DetalleRequest;
import com.taller220.web.dto.DiagnosticoRequest;
import com.taller220.web.dto.HistorialDto;
import com.taller220.web.dto.OrdenDto;
import com.taller220.web.dto.OrdenRequest;
import com.taller220.web.dto.OrdenResumenDto;
import com.taller220.web.dto.PageResponse;
import com.taller220.web.dto.PagoRequest;
import com.taller220.web.dto.TransicionRequest;
import com.taller220.web.mapper.DtoMapper;
import jakarta.persistence.criteria.Join;
import jakarta.persistence.criteria.JoinType;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.security.SecureRandom;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.Year;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

@Service
public class OrdenService {

    private final OrdenServicioRepository ordenRepository;
    private final EquipoRepository equipoRepository;
    private final UsuarioRepository usuarioRepository;
    private final RepuestoRepository repuestoRepository;
    private final CurrentUserService currentUserService;
    private final SecureRandom random = new SecureRandom();

    public OrdenService(OrdenServicioRepository ordenRepository,
                        EquipoRepository equipoRepository,
                        UsuarioRepository usuarioRepository,
                        RepuestoRepository repuestoRepository,
                        CurrentUserService currentUserService) {
        this.ordenRepository = ordenRepository;
        this.equipoRepository = equipoRepository;
        this.usuarioRepository = usuarioRepository;
        this.repuestoRepository = repuestoRepository;
        this.currentUserService = currentUserService;
    }

    @Transactional(readOnly = true)
    public PageResponse<OrdenResumenDto> listar(EstadoOrden estado, Long clienteId, Long tecnicoId,
                                                String q, LocalDate desde, LocalDate hasta,
                                                Pageable pageable) {
        Usuario actual = currentUserService.require();
        Specification<OrdenServicio> spec = (root, query, cb) -> cb.conjunction();

        if (estado != null) {
            spec = spec.and((root, query, cb) -> cb.equal(root.get("estado"), estado));
        }
        if (desde != null) {
            spec = spec.and((root, query, cb) ->
                    cb.greaterThanOrEqualTo(root.get("fechaRecepcion"), desde.atStartOfDay()));
        }
        if (hasta != null) {
            spec = spec.and((root, query, cb) ->
                    cb.lessThan(root.get("fechaRecepcion"), hasta.plusDays(1).atStartOfDay()));
        }
        if (q != null && !q.isBlank()) {
            String like = "%" + q.trim().toLowerCase() + "%";
            spec = spec.and((root, query, cb) -> {
                Join<OrdenServicio, Usuario> cliente = root.join("cliente", JoinType.LEFT);
                Join<OrdenServicio, Equipo> equipo = root.join("equipo", JoinType.LEFT);
                List<Predicate> opciones = new ArrayList<>();
                opciones.add(cb.like(cb.lower(root.get("codigo")), like));
                opciones.add(cb.like(cb.lower(root.get("fallaReportada")), like));
                opciones.add(cb.like(cb.lower(cliente.get("nombre")), like));
                opciones.add(cb.like(cb.lower(equipo.get("modelo")), like));
                return cb.or(opciones.toArray(new Predicate[0]));
            });
        }
        if (actual.getRol() == Rol.CLIENTE) {
            spec = spec.and((root, query, cb) -> cb.equal(root.get("cliente").get("id"), actual.getId()));
        } else if (actual.getRol() == Rol.TECNICO) {
            spec = spec.and((root, query, cb) -> cb.equal(root.get("tecnico").get("id"), actual.getId()));
        } else {
            if (clienteId != null) {
                spec = spec.and((root, query, cb) -> cb.equal(root.get("cliente").get("id"), clienteId));
            }
            if (tecnicoId != null) {
                spec = spec.and((root, query, cb) -> cb.equal(root.get("tecnico").get("id"), tecnicoId));
            }
        }

        Page<OrdenServicio> page = ordenRepository.findAll(spec, pageable);
        return PageResponse.of(page, DtoMapper::ordenResumen);
    }

    @Transactional(readOnly = true)
    public OrdenDto obtener(Long id) {
        return DtoMapper.orden(buscarConAcceso(id));
    }

    @Transactional(readOnly = true)
    public List<HistorialDto> historial(Long id) {
        OrdenServicio orden = buscarConAcceso(id);
        return orden.getHistorial().stream()
                .sorted(Comparator.comparing(HistorialEstado::getFecha))
                .map(DtoMapper::historial).toList();
    }

    @Transactional
    public OrdenDto crear(OrdenRequest request) {
        Usuario actual = currentUserService.require();
        if (actual.getRol() != Rol.CLIENTE) {
            throw ApiException.forbidden("Solo las cuentas de cliente pueden solicitar servicio.");
        }
        Equipo equipo = equipoRepository.findById(request.equipoId())
                .orElseThrow(() -> ApiException.notFound("Equipo no encontrado."));
        if (!equipo.isActivo()) {
            throw ApiException.badRequest("Este equipo está inactivo.");
        }
        if (!equipo.getCliente().getId().equals(actual.getId())) {
            throw ApiException.forbidden("El equipo no pertenece a tu cuenta.");
        }

        OrdenServicio orden = new OrdenServicio();
        orden.setCodigo(generarCodigo());
        orden.setCliente(actual);
        orden.setEquipo(equipo);
        orden.setEstado(EstadoOrden.RECIBIDO);
        orden.setPrioridad(request.prioridad());
        orden.setFallaReportada(request.fallaReportada().trim());
        orden.setFechaPromesa(request.fechaPromesa());
        orden.setObservaciones(request.observaciones());
        orden.setFechaRecepcion(LocalDateTime.now());
        orden.setManoObra(BigDecimal.ZERO);
        orden.setTotal(BigDecimal.ZERO);
        orden.setGarantiaDias(90);
        registrarHistorial(orden, null, EstadoOrden.RECIBIDO,
                "Solicitud creada por el cliente.", actual);

        return DtoMapper.orden(ordenRepository.save(orden));
    }

    @Transactional
    public OrdenDto asignar(Long id, AsignacionRequest request) {
        OrdenServicio orden = buscar(id);
        Usuario tecnico = usuarioRepository.findById(request.tecnicoId())
                .orElseThrow(() -> ApiException.notFound("Técnico no encontrado."));
        if (tecnico.getRol() != Rol.TECNICO || !tecnico.isActivo()) {
            throw ApiException.badRequest("Selecciona un técnico activo.");
        }
        if (orden.getEstado().esFinal()) {
            throw ApiException.conflict("No puedes asignar una orden cerrada o cancelada.");
        }
        Usuario actual = currentUserService.require();
        orden.setTecnico(tecnico);
        if (request.fechaPromesa() != null) {
            orden.setFechaPromesa(request.fechaPromesa());
        }
        registrarHistorial(orden, orden.getEstado(), orden.getEstado(),
                "Asignada a " + tecnico.getNombre() + ".", actual);
        return DtoMapper.orden(ordenRepository.save(orden));
    }

    @Transactional
    public OrdenDto guardarDiagnostico(Long id, DiagnosticoRequest request) {
        OrdenServicio orden = buscarParaGestionTecnica(id);
        if (!orden.getEstado().permiteEdicionTecnica()) {
            throw ApiException.conflict("La orden ya no admite cambios de diagnóstico.");
        }
        Usuario actual = currentUserService.require();
        orden.setDiagnostico(request.diagnostico().trim());
        orden.setManoObra(request.manoObra());
        recalcularTotal(orden);
        registrarHistorial(orden, orden.getEstado(), orden.getEstado(),
                "Diagnóstico y cotización actualizados.", actual);
        return DtoMapper.orden(ordenRepository.save(orden));
    }

    @Transactional
    public OrdenDto transicionar(Long id, TransicionRequest request) {
        OrdenServicio orden = buscar(id);
        Usuario actual = currentUserService.require();
        EstadoOrden anterior = orden.getEstado();
        EstadoOrden destino = request.estado();

        if (anterior == destino) {
            throw ApiException.badRequest("La orden ya está en ese estado.");
        }
        if (!anterior.puedeTransicionarA(destino)) {
            throw ApiException.conflict("No se puede pasar de " + anterior + " a " + destino + ".");
        }
        validarPermisoTransicion(orden, destino, actual);

        if (destino == EstadoOrden.ESPERANDO_APROBACION) {
            if (orden.getDiagnostico() == null || orden.getDiagnostico().isBlank()) {
                throw ApiException.badRequest("Registra el diagnóstico antes de enviar la cotización.");
            }
            if (orden.getTotal().compareTo(BigDecimal.ZERO) <= 0) {
                throw ApiException.badRequest("Agrega mano de obra o repuestos antes de cotizar.");
            }
        }
        if (destino == EstadoOrden.ENTREGADO) {
            if (orden.saldo().compareTo(BigDecimal.ZERO) > 0) {
                throw ApiException.conflict("La orden tiene un saldo pendiente de $" + orden.saldo() + ".");
            }
            orden.setFechaEntrega(LocalDateTime.now());
        }

        orden.setEstado(destino);
        registrarHistorial(orden, anterior, destino, request.comentario(), actual);
        return DtoMapper.orden(ordenRepository.save(orden));
    }

    @Transactional
    public OrdenDto agregarDetalle(Long id, DetalleRequest request) {
        OrdenServicio orden = buscarParaGestionTecnica(id);
        if (!orden.getEstado().permiteEdicionTecnica()) {
            throw ApiException.conflict("La orden ya no admite repuestos.");
        }
        Repuesto repuesto = repuestoRepository.findByIdForUpdate(request.repuestoId())
                .orElseThrow(() -> ApiException.notFound("Repuesto no encontrado."));
        if (!repuesto.isActivo()) {
            throw ApiException.badRequest("El repuesto está inactivo.");
        }
        if (!repuesto.tieneStock(request.cantidad())) {
            throw ApiException.conflict("Stock insuficiente de " + repuesto.getNombre()
                    + ". Disponible: " + repuesto.getStock() + ".");
        }

        DetalleRepuesto existente = orden.getDetalles().stream()
                .filter(d -> d.getRepuesto().getId().equals(repuesto.getId()))
                .findFirst().orElse(null);
        if (existente != null) {
            existente.setCantidad(existente.getCantidad() + request.cantidad());
            existente.recalcularSubtotal();
        } else {
            DetalleRepuesto detalle = new DetalleRepuesto();
            detalle.setOrden(orden);
            detalle.setRepuesto(repuesto);
            detalle.setCantidad(request.cantidad());
            detalle.setPrecioUnitario(repuesto.getPrecio());
            detalle.recalcularSubtotal();
            orden.getDetalles().add(detalle);
        }
        repuesto.setStock(repuesto.getStock() - request.cantidad());
        repuestoRepository.save(repuesto);
        recalcularTotal(orden);
        return DtoMapper.orden(ordenRepository.save(orden));
    }

    @Transactional
    public OrdenDto quitarDetalle(Long id, Long detalleId) {
        OrdenServicio orden = buscarParaGestionTecnica(id);
        if (!orden.getEstado().permiteEdicionTecnica()) {
            throw ApiException.conflict("La orden ya no admite cambios de repuestos.");
        }
        DetalleRepuesto detalle = orden.getDetalles().stream()
                .filter(d -> d.getId().equals(detalleId))
                .findFirst()
                .orElseThrow(() -> ApiException.notFound("El repuesto no pertenece a esta orden."));

        Repuesto repuesto = repuestoRepository.findByIdForUpdate(detalle.getRepuesto().getId())
                .orElseThrow(() -> ApiException.notFound("Repuesto no encontrado."));
        repuesto.setStock(repuesto.getStock() + detalle.getCantidad());
        repuestoRepository.save(repuesto);
        orden.getDetalles().remove(detalle);
        recalcularTotal(orden);
        return DtoMapper.orden(ordenRepository.save(orden));
    }

    @Transactional
    public OrdenDto registrarPago(Long id, PagoRequest request) {
        OrdenServicio orden = buscar(id);
        if (orden.getEstado() == EstadoOrden.CANCELADO || orden.getEstado() == EstadoOrden.RECHAZADO
                || orden.getEstado() == EstadoOrden.CERRADO) {
            throw ApiException.conflict("Esta orden no admite pagos.");
        }
        if (orden.getTotal().compareTo(BigDecimal.ZERO) <= 0) {
            throw ApiException.badRequest("La orden todavía no tiene un valor cotizado.");
        }
        if (request.monto().compareTo(orden.saldo()) > 0) {
            throw ApiException.badRequest("El pago supera el saldo pendiente de $" + orden.saldo() + ".");
        }
        Usuario actual = currentUserService.require();
        Pago pago = new Pago();
        pago.setOrden(orden);
        pago.setMonto(request.monto());
        pago.setMetodo(request.metodo());
        pago.setReferencia(request.referencia());
        pago.setFecha(LocalDateTime.now());
        pago.setRegistradoPor(actual);
        orden.getPagos().add(pago);
        return DtoMapper.orden(ordenRepository.save(orden));
    }

    @Transactional
    public OrdenDto calificar(Long id, CalificacionRequest request) {
        OrdenServicio orden = buscarConAcceso(id);
        Usuario actual = currentUserService.require();
        if (actual.getRol() != Rol.CLIENTE || !orden.getCliente().getId().equals(actual.getId())) {
            throw ApiException.forbidden("Solo el cliente de la orden puede calificar.");
        }
        if (orden.getEstado() != EstadoOrden.ENTREGADO && orden.getEstado() != EstadoOrden.CERRADO) {
            throw ApiException.conflict("Podrás calificar cuando el equipo haya sido entregado.");
        }
        if (orden.getCalificacion() != null) {
            throw ApiException.conflict("Esta orden ya fue calificada.");
        }
        Calificacion calificacion = new Calificacion();
        calificacion.setOrden(orden);
        calificacion.setPuntuacion(request.puntuacion());
        calificacion.setComentario(request.comentario());
        calificacion.setFecha(LocalDateTime.now());
        orden.setCalificacion(calificacion);

        if (orden.getEstado() == EstadoOrden.ENTREGADO) {
            orden.setEstado(EstadoOrden.CERRADO);
            registrarHistorial(orden, EstadoOrden.ENTREGADO, EstadoOrden.CERRADO,
                    "Servicio calificado y orden cerrada.", actual);
        }
        return DtoMapper.orden(ordenRepository.save(orden));
    }

    private void validarPermisoTransicion(OrdenServicio orden, EstadoOrden destino, Usuario actual) {
        boolean admin = actual.getRol() == Rol.ADMIN;
        boolean clientePropietario = actual.getRol() == Rol.CLIENTE
                && orden.getCliente().getId().equals(actual.getId());
        boolean tecnicoAsignado = actual.getRol() == Rol.TECNICO
                && orden.getTecnico() != null
                && orden.getTecnico().getId().equals(actual.getId());

        switch (destino) {
            case APROBADO, RECHAZADO -> {
                if (!admin && !clientePropietario) {
                    throw ApiException.forbidden("Solo el cliente puede aprobar o rechazar la cotización.");
                }
            }
            case ENTREGADO, CERRADO -> {
                if (!admin) {
                    throw ApiException.forbidden("Solo un administrador puede entregar o cerrar la orden.");
                }
            }
            case CANCELADO -> {
                if (!admin && !clientePropietario) {
                    throw ApiException.forbidden("No puedes cancelar esta orden.");
                }
            }
            default -> {
                if (!admin && !tecnicoAsignado) {
                    throw ApiException.forbidden("Solo el técnico asignado puede avanzar esta orden.");
                }
            }
        }
    }

    private OrdenServicio buscar(Long id) {
        return ordenRepository.findById(id)
                .orElseThrow(() -> ApiException.notFound("Orden no encontrada."));
    }

    private OrdenServicio buscarConAcceso(Long id) {
        OrdenServicio orden = buscar(id);
        Usuario actual = currentUserService.require();
        boolean admin = actual.getRol() == Rol.ADMIN;
        boolean propietario = actual.getRol() == Rol.CLIENTE
                && orden.getCliente().getId().equals(actual.getId());
        boolean tecnicoAsignado = actual.getRol() == Rol.TECNICO
                && orden.getTecnico() != null
                && orden.getTecnico().getId().equals(actual.getId());
        if (!admin && !propietario && !tecnicoAsignado) {
            throw ApiException.forbidden("No tienes acceso a esta orden.");
        }
        return orden;
    }

    private OrdenServicio buscarParaGestionTecnica(Long id) {
        OrdenServicio orden = buscar(id);
        Usuario actual = currentUserService.require();
        boolean admin = actual.getRol() == Rol.ADMIN;
        boolean tecnicoAsignado = actual.getRol() == Rol.TECNICO
                && orden.getTecnico() != null
                && orden.getTecnico().getId().equals(actual.getId());
        if (!admin && !tecnicoAsignado) {
            throw ApiException.forbidden("Solo el técnico asignado puede modificar esta orden.");
        }
        return orden;
    }

    private void recalcularTotal(OrdenServicio orden) {
        BigDecimal repuestos = orden.getDetalles().stream()
                .map(DetalleRepuesto::getSubtotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal manoObra = orden.getManoObra() != null ? orden.getManoObra() : BigDecimal.ZERO;
        orden.setTotal(manoObra.add(repuestos));
    }

    private void registrarHistorial(OrdenServicio orden, EstadoOrden anterior, EstadoOrden nuevo,
                                    String comentario, Usuario usuario) {
        HistorialEstado historial = new HistorialEstado();
        historial.setOrden(orden);
        historial.setEstadoAnterior(anterior);
        historial.setEstadoNuevo(nuevo);
        historial.setComentario(comentario);
        historial.setUsuario(usuario);
        historial.setFecha(LocalDateTime.now());
        orden.getHistorial().add(historial);
    }

    private String generarCodigo() {
        for (int i = 0; i < 25; i++) {
            String codigo = "OT-" + Year.now().getValue() + "-" + (1000 + random.nextInt(9000));
            if (!ordenRepository.existsByCodigo(codigo)) {
                return codigo;
            }
        }
        throw new IllegalStateException("No se pudo generar un código de orden único.");
    }
}
