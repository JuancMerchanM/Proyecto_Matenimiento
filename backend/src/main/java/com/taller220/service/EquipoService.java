package com.taller220.service;

import com.taller220.domain.Equipo;
import com.taller220.domain.Marca;
import com.taller220.domain.Rol;
import com.taller220.domain.TipoEquipo;
import com.taller220.domain.Usuario;
import com.taller220.exception.ApiException;
import com.taller220.repository.EquipoRepository;
import com.taller220.repository.MarcaRepository;
import com.taller220.repository.OrdenServicioRepository;
import com.taller220.repository.TipoEquipoRepository;
import com.taller220.security.CurrentUserService;
import com.taller220.web.dto.EquipoDto;
import com.taller220.web.dto.EquipoRequest;
import com.taller220.web.mapper.DtoMapper;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class EquipoService {

    private final EquipoRepository equipoRepository;
    private final TipoEquipoRepository tipoEquipoRepository;
    private final MarcaRepository marcaRepository;
    private final OrdenServicioRepository ordenRepository;
    private final CurrentUserService currentUserService;

    public EquipoService(EquipoRepository equipoRepository,
                         TipoEquipoRepository tipoEquipoRepository,
                         MarcaRepository marcaRepository,
                         OrdenServicioRepository ordenRepository,
                         CurrentUserService currentUserService) {
        this.equipoRepository = equipoRepository;
        this.tipoEquipoRepository = tipoEquipoRepository;
        this.marcaRepository = marcaRepository;
        this.ordenRepository = ordenRepository;
        this.currentUserService = currentUserService;
    }

    @Transactional(readOnly = true)
    public List<EquipoDto> listar() {
        Usuario actual = currentUserService.require();
        List<Equipo> equipos;
        if (actual.getRol() == Rol.ADMIN) {
            equipos = equipoRepository.findAll(Sort.by(Sort.Direction.DESC, "creadoEn"));
        } else if (actual.getRol() == Rol.CLIENTE) {
            equipos = equipoRepository.findByClienteIdAndActivoTrueOrderByCreadoEnDesc(actual.getId());
        } else {
            throw ApiException.forbidden("Los técnicos consultan los equipos desde sus órdenes.");
        }
        return equipos.stream().map(DtoMapper::equipo).toList();
    }

    @Transactional(readOnly = true)
    public EquipoDto obtener(Long id) {
        Equipo equipo = buscar(id);
        Usuario actual = currentUserService.require();
        boolean propietario = equipo.getCliente().getId().equals(actual.getId());
        boolean admin = actual.getRol() == Rol.ADMIN;
        boolean tecnicoAsignado = actual.getRol() == Rol.TECNICO
                && ordenRepository.existsByEquipoIdAndTecnicoId(id, actual.getId());
        if (!propietario && !admin && !tecnicoAsignado) {
            throw ApiException.forbidden("No tienes acceso a este equipo.");
        }
        return DtoMapper.equipo(equipo);
    }

    @Transactional
    public EquipoDto crear(EquipoRequest request) {
        Usuario actual = currentUserService.require();
        if (actual.getRol() != Rol.CLIENTE) {
            throw ApiException.forbidden("Solo las cuentas de cliente registran equipos.");
        }
        if (equipoRepository.existsByClienteIdAndNumeroSerieIgnoreCase(actual.getId(), request.numeroSerie().trim())) {
            throw ApiException.conflict("Ya tienes registrado un equipo con ese número de serie.");
        }
        Equipo equipo = new Equipo();
        equipo.setCliente(actual);
        aplicar(equipo, request);
        return DtoMapper.equipo(equipoRepository.save(equipo));
    }

    @Transactional
    public EquipoDto actualizar(Long id, EquipoRequest request) {
        Equipo equipo = buscar(id);
        Usuario actual = currentUserService.require();
        if (actual.getRol() != Rol.ADMIN && !equipo.getCliente().getId().equals(actual.getId())) {
            throw ApiException.forbidden("No puedes editar este equipo.");
        }
        String serie = request.numeroSerie().trim();
        if (!serie.equalsIgnoreCase(equipo.getNumeroSerie())
                && equipoRepository.existsByClienteIdAndNumeroSerieIgnoreCase(equipo.getCliente().getId(), serie)) {
            throw ApiException.conflict("Ya existe un equipo con ese número de serie.");
        }
        aplicar(equipo, request);
        return DtoMapper.equipo(equipoRepository.save(equipo));
    }

    @Transactional
    public void desactivar(Long id) {
        Equipo equipo = buscar(id);
        Usuario actual = currentUserService.require();
        if (actual.getRol() != Rol.ADMIN && !equipo.getCliente().getId().equals(actual.getId())) {
            throw ApiException.forbidden("No puedes eliminar este equipo.");
        }
        equipo.setActivo(false);
        equipoRepository.save(equipo);
    }

    private void aplicar(Equipo equipo, EquipoRequest request) {
        TipoEquipo tipo = tipoEquipoRepository.findById(request.tipoEquipoId())
                .orElseThrow(() -> ApiException.notFound("Tipo de equipo no encontrado."));
        Marca marca = marcaRepository.findById(request.marcaId())
                .orElseThrow(() -> ApiException.notFound("Marca no encontrada."));
        if (!tipo.isActivo() || !marca.isActivo()) {
            throw ApiException.badRequest("El tipo de equipo o la marca ya no está disponible.");
        }
        equipo.setTipoEquipo(tipo);
        equipo.setMarca(marca);
        equipo.setModelo(request.modelo().trim());
        equipo.setNumeroSerie(request.numeroSerie().trim());
        equipo.setFechaCompra(request.fechaCompra());
        equipo.setFotoUrl(request.fotoUrl());
        equipo.setNotas(request.notas());
        equipo.setActivo(true);
    }

    private Equipo buscar(Long id) {
        return equipoRepository.findById(id)
                .orElseThrow(() -> ApiException.notFound("Equipo no encontrado."));
    }
}
