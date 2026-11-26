package com.taller220.web.mapper;

import com.taller220.domain.Calificacion;
import com.taller220.domain.Cita;
import com.taller220.domain.DetalleRepuesto;
import com.taller220.domain.Equipo;
import com.taller220.domain.HistorialEstado;
import com.taller220.domain.Marca;
import com.taller220.domain.OrdenServicio;
import com.taller220.domain.Pago;
import com.taller220.domain.Repuesto;
import com.taller220.domain.TipoEquipo;
import com.taller220.domain.Usuario;
import com.taller220.web.dto.CalificacionDto;
import com.taller220.web.dto.CitaDto;
import com.taller220.web.dto.DetalleDto;
import com.taller220.web.dto.EquipoDto;
import com.taller220.web.dto.HistorialDto;
import com.taller220.web.dto.MarcaDto;
import com.taller220.web.dto.OrdenDto;
import com.taller220.web.dto.OrdenResumenDto;
import com.taller220.web.dto.PagoDto;
import com.taller220.web.dto.RepuestoDto;
import com.taller220.web.dto.TipoEquipoDto;
import com.taller220.web.dto.UsuarioDto;

import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;

public final class DtoMapper {

    private DtoMapper() {
    }

    public static UsuarioDto usuario(Usuario u) {
        if (u == null) {
            return null;
        }
        return new UsuarioDto(u.getId(), u.getNombre(), u.getEmail(), u.getTelefono(),
                u.getRol(), u.isActivo(), u.getCreadoEn());
    }

    public static TipoEquipoDto tipoEquipo(TipoEquipo t) {
        return new TipoEquipoDto(t.getId(), t.getNombre(), t.getIcono(), t.isActivo());
    }

    public static MarcaDto marca(Marca m) {
        return new MarcaDto(m.getId(), m.getNombre(), m.isActivo());
    }

    public static RepuestoDto repuesto(Repuesto r) {
        return new RepuestoDto(r.getId(), r.getSku(), r.getNombre(), r.getCategoria(),
                r.getStock(), r.getStockMinimo(), r.getPrecio(), r.isActivo(),
                r.getStock() <= r.getStockMinimo());
    }

    public static EquipoDto equipo(Equipo e) {
        return new EquipoDto(
                e.getId(),
                e.getTipoEquipo().getId(),
                e.getTipoEquipo().getNombre(),
                e.getTipoEquipo().getIcono(),
                e.getMarca().getId(),
                e.getMarca().getNombre(),
                e.getModelo(),
                e.getNumeroSerie(),
                e.getFechaCompra(),
                e.getFotoUrl(),
                e.getNotas(),
                e.isActivo(),
                e.getOrdenes().size(),
                e.getCreadoEn()
        );
    }

    public static DetalleDto detalle(DetalleRepuesto d) {
        return new DetalleDto(d.getId(), d.getRepuesto().getId(), d.getRepuesto().getSku(),
                d.getRepuesto().getNombre(), d.getCantidad(), d.getPrecioUnitario(), d.getSubtotal());
    }

    public static PagoDto pago(Pago p) {
        return new PagoDto(p.getId(), p.getMonto(), p.getMetodo(), p.getReferencia(),
                p.getFecha(), p.getRegistradoPor().getNombre());
    }

    public static HistorialDto historial(HistorialEstado h) {
        return new HistorialDto(h.getId(), h.getEstadoAnterior(), h.getEstadoNuevo(),
                h.getComentario(), h.getUsuario().getNombre(), h.getFecha());
    }

    public static CalificacionDto calificacion(Calificacion c) {
        if (c == null) {
            return null;
        }
        return new CalificacionDto(c.getId(), c.getPuntuacion(), c.getComentario(), c.getFecha());
    }

    public static CitaDto cita(Cita c) {
        return new CitaDto(c.getId(), c.getOrden().getId(), c.getOrden().getCodigo(),
                c.getTecnico().getId(), c.getTecnico().getNombre(), c.getFechaHora(),
                c.getTipo(), c.getNotas());
    }

    public static String equipoResumen(Equipo e) {
        return e.getTipoEquipo().getNombre() + " " + e.getMarca().getNombre() + " " + e.getModelo();
    }

    public static OrdenResumenDto ordenResumen(OrdenServicio o) {
        return new OrdenResumenDto(
                o.getId(),
                o.getCodigo(),
                o.getEstado(),
                o.getPrioridad(),
                o.getCliente().getNombre(),
                o.getTecnico() != null ? o.getTecnico().getNombre() : null,
                equipoResumen(o.getEquipo()),
                o.getFallaReportada(),
                o.getFechaRecepcion(),
                o.getFechaPromesa(),
                o.getTotal(),
                o.saldo()
        );
    }

    public static OrdenDto orden(OrdenServicio o) {
        List<DetalleDto> detalles = o.getDetalles().stream()
                .sorted(Comparator.comparing(DetalleRepuesto::getId))
                .map(DtoMapper::detalle).toList();
        List<PagoDto> pagos = o.getPagos().stream()
                .sorted(Comparator.comparing(Pago::getFecha))
                .map(DtoMapper::pago).toList();
        List<HistorialDto> historial = o.getHistorial().stream()
                .sorted(Comparator.comparing(HistorialEstado::getFecha))
                .map(DtoMapper::historial).toList();
        List<CitaDto> citas = o.getCitas().stream()
                .sorted(Comparator.comparing(Cita::getFechaHora))
                .map(DtoMapper::cita).toList();

        LocalDate garantiaHasta = o.getFechaEntrega() != null
                ? o.getFechaEntrega().toLocalDate().plusDays(o.getGarantiaDias())
                : null;

        return new OrdenDto(
                o.getId(),
                o.getCodigo(),
                o.getEstado(),
                o.getPrioridad(),
                o.getFallaReportada(),
                o.getDiagnostico(),
                o.getObservaciones(),
                o.getFechaRecepcion(),
                o.getFechaPromesa(),
                o.getFechaEntrega(),
                o.getManoObra(),
                o.getTotal(),
                o.totalPagado(),
                o.saldo(),
                o.getGarantiaDias(),
                garantiaHasta,
                usuario(o.getCliente()),
                usuario(o.getTecnico()),
                equipo(o.getEquipo()),
                detalles,
                pagos,
                historial,
                calificacion(o.getCalificacion()),
                citas,
                o.getCreadoEn()
        );
    }
}
