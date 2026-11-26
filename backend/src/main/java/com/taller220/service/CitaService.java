package com.taller220.service;

import com.taller220.domain.Cita;
import com.taller220.domain.OrdenServicio;
import com.taller220.domain.Rol;
import com.taller220.domain.Usuario;
import com.taller220.exception.ApiException;
import com.taller220.repository.CitaRepository;
import com.taller220.repository.OrdenServicioRepository;
import com.taller220.repository.UsuarioRepository;
import com.taller220.security.CurrentUserService;
import com.taller220.web.dto.CitaDto;
import com.taller220.web.dto.CitaRequest;
import com.taller220.web.mapper.DtoMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class CitaService {

    private final CitaRepository citaRepository;
    private final OrdenServicioRepository ordenRepository;
    private final UsuarioRepository usuarioRepository;
    private final CurrentUserService currentUserService;

    public CitaService(CitaRepository citaRepository,
                       OrdenServicioRepository ordenRepository,
                       UsuarioRepository usuarioRepository,
                       CurrentUserService currentUserService) {
        this.citaRepository = citaRepository;
        this.ordenRepository = ordenRepository;
        this.usuarioRepository = usuarioRepository;
        this.currentUserService = currentUserService;
    }

    @Transactional(readOnly = true)
    public List<CitaDto> listar(LocalDate desde, LocalDate hasta) {
        Usuario actual = currentUserService.require();
        LocalDateTime inicio = (desde != null ? desde : LocalDate.now()).atStartOfDay();
        LocalDateTime fin = (hasta != null ? hasta : LocalDate.now().plusDays(14)).atTime(23, 59, 59);
        List<Cita> citas = actual.getRol() == Rol.ADMIN
                ? citaRepository.findByFechaHoraBetweenOrderByFechaHoraAsc(inicio, fin)
                : citaRepository.findByTecnicoIdAndFechaHoraBetweenOrderByFechaHoraAsc(actual.getId(), inicio, fin);
        return citas.stream().map(DtoMapper::cita).toList();
    }

    @Transactional
    public CitaDto crear(CitaRequest request) {
        Usuario actual = currentUserService.require();
        if (actual.getRol() == Rol.CLIENTE) {
            throw ApiException.forbidden("Solo el taller agenda citas.");
        }
        Usuario tecnico = usuarioRepository.findById(request.tecnicoId())
                .orElseThrow(() -> ApiException.notFound("Técnico no encontrado."));
        if (tecnico.getRol() != Rol.TECNICO) {
            throw ApiException.badRequest("La cita debe asignarse a un técnico.");
        }
        if (actual.getRol() == Rol.TECNICO && !tecnico.getId().equals(actual.getId())) {
            throw ApiException.forbidden("Solo puedes agendar citas propias.");
        }
        OrdenServicio orden = ordenRepository.findById(request.ordenId())
                .orElseThrow(() -> ApiException.notFound("Orden no encontrada."));
        if (orden.getEstado().esFinal()) {
            throw ApiException.conflict("No puedes agendar una orden finalizada.");
        }

        Cita cita = new Cita();
        cita.setOrden(orden);
        cita.setTecnico(tecnico);
        cita.setFechaHora(request.fechaHora());
        cita.setTipo(request.tipo());
        cita.setNotas(request.notas());
        return DtoMapper.cita(citaRepository.save(cita));
    }

    @Transactional
    public void eliminar(Long id) {
        Cita cita = citaRepository.findById(id)
                .orElseThrow(() -> ApiException.notFound("Cita no encontrada."));
        Usuario actual = currentUserService.require();
        if (actual.getRol() != Rol.ADMIN && !cita.getTecnico().getId().equals(actual.getId())) {
            throw ApiException.forbidden("No puedes eliminar esta cita.");
        }
        citaRepository.delete(cita);
    }
}
