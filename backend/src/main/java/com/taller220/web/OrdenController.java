package com.taller220.web;

import com.taller220.domain.EstadoOrden;
import com.taller220.service.OrdenService;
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
import jakarta.validation.Valid;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/v1/ordenes")
public class OrdenController {

    private final OrdenService ordenService;

    public OrdenController(OrdenService ordenService) {
        this.ordenService = ordenService;
    }

    @GetMapping
    public PageResponse<OrdenResumenDto> listar(
            @RequestParam(required = false) EstadoOrden estado,
            @RequestParam(required = false) Long clienteId,
            @RequestParam(required = false) Long tecnicoId,
            @RequestParam(required = false) String q,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate desde,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate hasta,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        Pageable pageable = PageRequest.of(Math.max(page, 0), Math.min(Math.max(size, 1), 100),
                Sort.by(Sort.Direction.DESC, "fechaRecepcion"));
        return ordenService.listar(estado, clienteId, tecnicoId, q, desde, hasta, pageable);
    }

    @GetMapping("/{id}")
    public OrdenDto obtener(@PathVariable Long id) {
        return ordenService.obtener(id);
    }

    @GetMapping("/{id}/historial")
    public List<HistorialDto> historial(@PathVariable Long id) {
        return ordenService.historial(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public OrdenDto crear(@Valid @RequestBody OrdenRequest request) {
        return ordenService.crear(request);
    }

    @PatchMapping("/{id}/asignacion")
    @PreAuthorize("hasRole('ADMIN')")
    public OrdenDto asignar(@PathVariable Long id, @Valid @RequestBody AsignacionRequest request) {
        return ordenService.asignar(id, request);
    }

    @PutMapping("/{id}/diagnostico")
    public OrdenDto diagnostico(@PathVariable Long id, @Valid @RequestBody DiagnosticoRequest request) {
        return ordenService.guardarDiagnostico(id, request);
    }

    @PostMapping("/{id}/transiciones")
    public OrdenDto transicionar(@PathVariable Long id, @Valid @RequestBody TransicionRequest request) {
        return ordenService.transicionar(id, request);
    }

    @PostMapping("/{id}/repuestos")
    public OrdenDto agregarRepuesto(@PathVariable Long id, @Valid @RequestBody DetalleRequest request) {
        return ordenService.agregarDetalle(id, request);
    }

    @DeleteMapping("/{id}/repuestos/{detalleId}")
    public OrdenDto quitarRepuesto(@PathVariable Long id, @PathVariable Long detalleId) {
        return ordenService.quitarDetalle(id, detalleId);
    }

    @PostMapping("/{id}/pagos")
    @PreAuthorize("hasRole('ADMIN')")
    public OrdenDto registrarPago(@PathVariable Long id, @Valid @RequestBody PagoRequest request) {
        return ordenService.registrarPago(id, request);
    }

    @PostMapping("/{id}/calificacion")
    public OrdenDto calificar(@PathVariable Long id, @Valid @RequestBody CalificacionRequest request) {
        return ordenService.calificar(id, request);
    }
}
