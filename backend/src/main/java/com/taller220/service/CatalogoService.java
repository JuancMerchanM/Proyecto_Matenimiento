package com.taller220.service;

import com.taller220.domain.Marca;
import com.taller220.domain.Repuesto;
import com.taller220.domain.TipoEquipo;
import com.taller220.exception.ApiException;
import com.taller220.repository.EquipoRepository;
import com.taller220.repository.MarcaRepository;
import com.taller220.repository.RepuestoRepository;
import com.taller220.repository.TipoEquipoRepository;
import com.taller220.web.dto.MarcaDto;
import com.taller220.web.dto.MarcaRequest;
import com.taller220.web.dto.RepuestoDto;
import com.taller220.web.dto.RepuestoRequest;
import com.taller220.web.dto.TipoEquipoDto;
import com.taller220.web.dto.TipoEquipoRequest;
import com.taller220.web.mapper.DtoMapper;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class CatalogoService {

    private final TipoEquipoRepository tipoEquipoRepository;
    private final MarcaRepository marcaRepository;
    private final RepuestoRepository repuestoRepository;
    private final EquipoRepository equipoRepository;

    public CatalogoService(TipoEquipoRepository tipoEquipoRepository,
                           MarcaRepository marcaRepository,
                           RepuestoRepository repuestoRepository,
                           EquipoRepository equipoRepository) {
        this.tipoEquipoRepository = tipoEquipoRepository;
        this.marcaRepository = marcaRepository;
        this.repuestoRepository = repuestoRepository;
        this.equipoRepository = equipoRepository;
    }

    @Transactional(readOnly = true)
    public List<TipoEquipoDto> tipos() {
        return tipoEquipoRepository.findByActivoTrueOrderByNombreAsc().stream()
                .map(DtoMapper::tipoEquipo).toList();
    }

    @Transactional
    public TipoEquipoDto crearTipo(TipoEquipoRequest request) {
        TipoEquipo tipo = new TipoEquipo();
        tipo.setNombre(request.nombre().trim());
        tipo.setIcono(request.icono());
        return DtoMapper.tipoEquipo(tipoEquipoRepository.save(tipo));
    }

    @Transactional
    public TipoEquipoDto actualizarTipo(Long id, TipoEquipoRequest request) {
        TipoEquipo tipo = tipoEquipoRepository.findById(id)
                .orElseThrow(() -> ApiException.notFound("Tipo de equipo no encontrado."));
        tipo.setNombre(request.nombre().trim());
        tipo.setIcono(request.icono());
        return DtoMapper.tipoEquipo(tipoEquipoRepository.save(tipo));
    }

    @Transactional
    public void desactivarTipo(Long id) {
        TipoEquipo tipo = tipoEquipoRepository.findById(id)
                .orElseThrow(() -> ApiException.notFound("Tipo de equipo no encontrado."));
        if (equipoRepository.existsByTipoEquipoId(id)) {
            tipo.setActivo(false);
            tipoEquipoRepository.save(tipo);
        } else {
            tipoEquipoRepository.delete(tipo);
        }
    }

    @Transactional(readOnly = true)
    public List<MarcaDto> marcas() {
        return marcaRepository.findByActivoTrueOrderByNombreAsc().stream()
                .map(DtoMapper::marca).toList();
    }

    @Transactional
    public MarcaDto crearMarca(MarcaRequest request) {
        Marca marca = new Marca();
        marca.setNombre(request.nombre().trim());
        return DtoMapper.marca(marcaRepository.save(marca));
    }

    @Transactional
    public MarcaDto actualizarMarca(Long id, MarcaRequest request) {
        Marca marca = marcaRepository.findById(id)
                .orElseThrow(() -> ApiException.notFound("Marca no encontrada."));
        marca.setNombre(request.nombre().trim());
        return DtoMapper.marca(marcaRepository.save(marca));
    }

    @Transactional
    public void desactivarMarca(Long id) {
        Marca marca = marcaRepository.findById(id)
                .orElseThrow(() -> ApiException.notFound("Marca no encontrada."));
        if (equipoRepository.existsByMarcaId(id)) {
            marca.setActivo(false);
            marcaRepository.save(marca);
        } else {
            marcaRepository.delete(marca);
        }
    }

    @Transactional(readOnly = true)
    public List<RepuestoDto> repuestos() {
        return repuestoRepository.findAll(Sort.by(Sort.Direction.ASC, "nombre")).stream()
                .filter(Repuesto::isActivo)
                .map(DtoMapper::repuesto).toList();
    }

    @Transactional(readOnly = true)
    public List<RepuestoDto> stockBajo() {
        return repuestoRepository.findStockBajo().stream().map(DtoMapper::repuesto).toList();
    }

    @Transactional
    public RepuestoDto crearRepuesto(RepuestoRequest request) {
        if (repuestoRepository.existsBySkuIgnoreCase(request.sku().trim())) {
            throw ApiException.conflict("Ya existe un repuesto con ese SKU.");
        }
        Repuesto repuesto = new Repuesto();
        aplicar(repuesto, request);
        return DtoMapper.repuesto(repuestoRepository.save(repuesto));
    }

    @Transactional
    public RepuestoDto actualizarRepuesto(Long id, RepuestoRequest request) {
        Repuesto repuesto = repuestoRepository.findById(id)
                .orElseThrow(() -> ApiException.notFound("Repuesto no encontrado."));
        if (repuestoRepository.existsBySkuIgnoreCaseAndIdNot(request.sku().trim(), id)) {
            throw ApiException.conflict("Ya existe un repuesto con ese SKU.");
        }
        aplicar(repuesto, request);
        return DtoMapper.repuesto(repuestoRepository.save(repuesto));
    }

    @Transactional
    public void desactivarRepuesto(Long id) {
        Repuesto repuesto = repuestoRepository.findById(id)
                .orElseThrow(() -> ApiException.notFound("Repuesto no encontrado."));
        repuesto.setActivo(false);
        repuestoRepository.save(repuesto);
    }

    private void aplicar(Repuesto repuesto, RepuestoRequest request) {
        repuesto.setSku(request.sku().trim().toUpperCase());
        repuesto.setNombre(request.nombre().trim());
        repuesto.setCategoria(request.categoria());
        repuesto.setStock(request.stock());
        repuesto.setStockMinimo(request.stockMinimo());
        repuesto.setPrecio(request.precio());
        repuesto.setActivo(true);
    }
}
