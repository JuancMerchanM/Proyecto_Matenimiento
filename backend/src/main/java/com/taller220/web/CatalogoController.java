package com.taller220.web;

import com.taller220.service.CatalogoService;
import com.taller220.web.dto.MarcaDto;
import com.taller220.web.dto.MarcaRequest;
import com.taller220.web.dto.RepuestoDto;
import com.taller220.web.dto.RepuestoRequest;
import com.taller220.web.dto.TipoEquipoDto;
import com.taller220.web.dto.TipoEquipoRequest;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1")
public class CatalogoController {

    private final CatalogoService catalogoService;

    public CatalogoController(CatalogoService catalogoService) {
        this.catalogoService = catalogoService;
    }

    @GetMapping("/tipos-equipo")
    public List<TipoEquipoDto> tipos() {
        return catalogoService.tipos();
    }

    @PostMapping("/tipos-equipo")
    @PreAuthorize("hasRole('ADMIN')")
    @ResponseStatus(HttpStatus.CREATED)
    public TipoEquipoDto crearTipo(@Valid @RequestBody TipoEquipoRequest request) {
        return catalogoService.crearTipo(request);
    }

    @PutMapping("/tipos-equipo/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public TipoEquipoDto actualizarTipo(@PathVariable Long id, @Valid @RequestBody TipoEquipoRequest request) {
        return catalogoService.actualizarTipo(id, request);
    }

    @DeleteMapping("/tipos-equipo/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void desactivarTipo(@PathVariable Long id) {
        catalogoService.desactivarTipo(id);
    }

    @GetMapping("/marcas")
    public List<MarcaDto> marcas() {
        return catalogoService.marcas();
    }

    @PostMapping("/marcas")
    @PreAuthorize("hasRole('ADMIN')")
    @ResponseStatus(HttpStatus.CREATED)
    public MarcaDto crearMarca(@Valid @RequestBody MarcaRequest request) {
        return catalogoService.crearMarca(request);
    }

    @PutMapping("/marcas/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public MarcaDto actualizarMarca(@PathVariable Long id, @Valid @RequestBody MarcaRequest request) {
        return catalogoService.actualizarMarca(id, request);
    }

    @DeleteMapping("/marcas/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void desactivarMarca(@PathVariable Long id) {
        catalogoService.desactivarMarca(id);
    }

    @GetMapping("/repuestos")
    public List<RepuestoDto> repuestos() {
        return catalogoService.repuestos();
    }

    @GetMapping("/repuestos/stock-bajo")
    @PreAuthorize("hasRole('ADMIN')")
    public List<RepuestoDto> stockBajo() {
        return catalogoService.stockBajo();
    }

    @PostMapping("/repuestos")
    @PreAuthorize("hasRole('ADMIN')")
    @ResponseStatus(HttpStatus.CREATED)
    public RepuestoDto crearRepuesto(@Valid @RequestBody RepuestoRequest request) {
        return catalogoService.crearRepuesto(request);
    }

    @PutMapping("/repuestos/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public RepuestoDto actualizarRepuesto(@PathVariable Long id, @Valid @RequestBody RepuestoRequest request) {
        return catalogoService.actualizarRepuesto(id, request);
    }

    @DeleteMapping("/repuestos/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void desactivarRepuesto(@PathVariable Long id) {
        catalogoService.desactivarRepuesto(id);
    }
}
