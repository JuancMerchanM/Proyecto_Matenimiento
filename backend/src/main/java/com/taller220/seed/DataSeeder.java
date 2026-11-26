package com.taller220.seed;

import com.taller220.domain.Calificacion;
import com.taller220.domain.DetalleRepuesto;
import com.taller220.domain.Equipo;
import com.taller220.domain.EstadoOrden;
import com.taller220.domain.HistorialEstado;
import com.taller220.domain.Marca;
import com.taller220.domain.MetodoPago;
import com.taller220.domain.OrdenServicio;
import com.taller220.domain.Pago;
import com.taller220.domain.Prioridad;
import com.taller220.domain.Repuesto;
import com.taller220.domain.Rol;
import com.taller220.domain.TipoEquipo;
import com.taller220.domain.Usuario;
import com.taller220.repository.EquipoRepository;
import com.taller220.repository.MarcaRepository;
import com.taller220.repository.OrdenServicioRepository;
import com.taller220.repository.RepuestoRepository;
import com.taller220.repository.TipoEquipoRepository;
import com.taller220.repository.UsuarioRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.Year;

@Component
@ConditionalOnProperty(name = "app.seed.enabled", havingValue = "true")
public class DataSeeder implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DataSeeder.class);

    private final UsuarioRepository usuarioRepository;
    private final TipoEquipoRepository tipoEquipoRepository;
    private final MarcaRepository marcaRepository;
    private final EquipoRepository equipoRepository;
    private final RepuestoRepository repuestoRepository;
    private final OrdenServicioRepository ordenRepository;
    private final PasswordEncoder passwordEncoder;
    private final String demoPassword;

    public DataSeeder(UsuarioRepository usuarioRepository,
                      TipoEquipoRepository tipoEquipoRepository,
                      MarcaRepository marcaRepository,
                      EquipoRepository equipoRepository,
                      RepuestoRepository repuestoRepository,
                      OrdenServicioRepository ordenRepository,
                      PasswordEncoder passwordEncoder,
                      @Value("${app.demo-password}") String demoPassword) {
        this.usuarioRepository = usuarioRepository;
        this.tipoEquipoRepository = tipoEquipoRepository;
        this.marcaRepository = marcaRepository;
        this.equipoRepository = equipoRepository;
        this.repuestoRepository = repuestoRepository;
        this.ordenRepository = ordenRepository;
        this.passwordEncoder = passwordEncoder;
        this.demoPassword = demoPassword;
    }

    @Override
    @Transactional
    public void run(String... args) {
        if (usuarioRepository.count() > 0) {
            log.info("Datos existentes detectados; el seeder no hace cambios.");
            return;
        }
        log.info("Cargando datos de demostración de Taller 220...");

        Usuario admin = usuario("Administrador Taller", "admin@taller220.ec", "0991000001", Rol.ADMIN);
        Usuario carlos = usuario("Carlos Mera", "tecnico@taller220.ec", "0991000002", Rol.TECNICO);
        Usuario lucia = usuario("Lucía Ortiz", "lucia@taller220.ec", "0991000003", Rol.TECNICO);
        Usuario ana = usuario("Ana Torres", "cliente@taller220.ec", "0991000004", Rol.CLIENTE);
        Usuario marco = usuario("Marco Salas", "marco@taller220.ec", "0991000005", Rol.CLIENTE);

        TipoEquipo refrigeracion = tipo("Refrigeración", "fridge");
        TipoEquipo lavado = tipo("Lavado", "washer");
        TipoEquipo cocina = tipo("Cocina", "microwave");
        TipoEquipo climatizacion = tipo("Climatización", "ac");
        TipoEquipo electronica = tipo("Electrónica", "tv");

        Marca samsung = marca("Samsung");
        Marca lg = marca("LG");
        Marca whirlpool = marca("Whirlpool");
        Marca mabe = marca("Mabe");
        Marca bosch = marca("Bosch");
        marca("Electrolux");

        Repuesto compresor = repuesto("REP-001", "Compresor 1/4 HP", "Refrigeración", 3, 2, "185.00");
        Repuesto termostato = repuesto("REP-002", "Termostato digital", "Refrigeración", 3, 3, "32.50");
        Repuesto correa = repuesto("REP-003", "Correa de lavadora", "Lavado", 11, 4, "14.75");
        Repuesto capacitor = repuesto("REP-004", "Capacitor 35 uF", "Eléctrico", 2, 5, "9.90");
        Repuesto resistencia = repuesto("REP-005", "Resistencia de horno", "Cocina", 6, 2, "28.00");
        Repuesto placa = repuesto("REP-006", "Placa electrónica universal", "Electrónica", 1, 2, "96.00");

        Equipo nevera = equipo(ana, refrigeracion, samsung, "RT38 No Frost", "RF-8842-A",
                LocalDate.now().minusYears(4), "Nevera de dos puertas, 380 L.");
        Equipo lavadora = equipo(ana, lavado, lg, "WM22 Carga frontal", "LV-7710-B",
                LocalDate.now().minusYears(3), "Lavadora de 22 lb.");
        Equipo microondas = equipo(ana, cocina, whirlpool, "WM-900", "MW-3341-C",
                LocalDate.now().minusYears(2), "Microondas de 30 L.");
        Equipo aire = equipo(marco, climatizacion, bosch, "Climate 12000 BTU", "AC-3321-D",
                LocalDate.now().minusYears(1), "Split inverter.");

        LocalDateTime ahora = LocalDateTime.now();

        // Orden cerrada, pagada y calificada
        OrdenServicio cerrada = new OrdenServicio();
        cerrada.setCodigo("OT-" + Year.now().getValue() + "-0148");
        cerrada.setCliente(ana);
        cerrada.setTecnico(carlos);
        cerrada.setEquipo(nevera);
        cerrada.setEstado(EstadoOrden.CERRADO);
        cerrada.setPrioridad(Prioridad.ALTA);
        cerrada.setFallaReportada("No enfría y hace un ruido fuerte al arrancar el compresor.");
        cerrada.setDiagnostico("Compresor con bobina abierta. Se reemplaza y se recarga el circuito.");
        cerrada.setFechaRecepcion(ahora.minusDays(12));
        cerrada.setFechaPromesa(LocalDate.now().minusDays(6));
        cerrada.setFechaEntrega(ahora.minusDays(5));
        cerrada.setManoObra(new BigDecimal("80.00"));
        cerrada.setGarantiaDias(90);
        detalle(cerrada, compresor, 1);
        recalcular(cerrada);
        pago(cerrada, new BigDecimal("265.00"), admin, ahora.minusDays(5), "Transferencia #4482");
        historial(cerrada, null, EstadoOrden.RECIBIDO, "Solicitud creada por el cliente.", ana, ahora.minusDays(12));
        historial(cerrada, EstadoOrden.RECIBIDO, EstadoOrden.DIAGNOSTICO, "Equipo recibido en el taller.", carlos, ahora.minusDays(11));
        historial(cerrada, EstadoOrden.DIAGNOSTICO, EstadoOrden.ESPERANDO_APROBACION, "Cotización enviada.", carlos, ahora.minusDays(11));
        historial(cerrada, EstadoOrden.ESPERANDO_APROBACION, EstadoOrden.APROBADO, "Cliente aprueba la cotización.", ana, ahora.minusDays(10));
        historial(cerrada, EstadoOrden.APROBADO, EstadoOrden.EN_REPARACION, "Inicia reparación.", carlos, ahora.minusDays(9));
        historial(cerrada, EstadoOrden.EN_REPARACION, EstadoOrden.LISTO, "Pruebas completadas.", carlos, ahora.minusDays(6));
        historial(cerrada, EstadoOrden.LISTO, EstadoOrden.ENTREGADO, "Equipo entregado y pagado.", admin, ahora.minusDays(5));
        Calificacion calificacion = new Calificacion();
        calificacion.setOrden(cerrada);
        calificacion.setPuntuacion(5);
        calificacion.setComentario("Quedó como nueva y me explicaron todo el trabajo.");
        calificacion.setFecha(ahora.minusDays(4));
        cerrada.setCalificacion(calificacion);
        historial(cerrada, EstadoOrden.ENTREGADO, EstadoOrden.CERRADO, "Servicio calificado y orden cerrada.", ana, ahora.minusDays(4));
        ordenRepository.save(cerrada);

        // Orden en reparación con repuesto
        OrdenServicio enReparacion = new OrdenServicio();
        enReparacion.setCodigo("OT-" + Year.now().getValue() + "-0151");
        enReparacion.setCliente(ana);
        enReparacion.setTecnico(carlos);
        enReparacion.setEquipo(lavadora);
        enReparacion.setEstado(EstadoOrden.EN_REPARACION);
        enReparacion.setPrioridad(Prioridad.MEDIA);
        enReparacion.setFallaReportada("El tambor no gira y se escucha un chillido.");
        enReparacion.setDiagnostico("Correa desgastada y polea con juego. Se cambia la correa y se ajusta la polea.");
        enReparacion.setFechaRecepcion(ahora.minusDays(2));
        enReparacion.setFechaPromesa(LocalDate.now().plusDays(2));
        enReparacion.setManoObra(new BigDecimal("45.00"));
        detalle(enReparacion, correa, 1);
        recalcular(enReparacion);
        historial(enReparacion, null, EstadoOrden.RECIBIDO, "Solicitud creada por el cliente.", ana, ahora.minusDays(2));
        historial(enReparacion, EstadoOrden.RECIBIDO, EstadoOrden.DIAGNOSTICO, "Equipo recibido.", carlos, ahora.minusDays(1));
        historial(enReparacion, EstadoOrden.DIAGNOSTICO, EstadoOrden.ESPERANDO_APROBACION, "Cotización enviada.", carlos, ahora.minusDays(1));
        historial(enReparacion, EstadoOrden.ESPERANDO_APROBACION, EstadoOrden.APROBADO, "Cliente aprueba.", ana, ahora.minusHours(20));
        historial(enReparacion, EstadoOrden.APROBADO, EstadoOrden.EN_REPARACION, "Reparación en curso.", carlos, ahora.minusHours(6));
        ordenRepository.save(enReparacion);

        // Orden recibida sin técnico
        OrdenServicio recibida = new OrdenServicio();
        recibida.setCodigo("OT-" + Year.now().getValue() + "-0155");
        recibida.setCliente(ana);
        recibida.setEquipo(microondas);
        recibida.setEstado(EstadoOrden.RECIBIDO);
        recibida.setPrioridad(Prioridad.ALTA);
        recibida.setFallaReportada("Enciende la luz pero no calienta los alimentos.");
        recibida.setFechaRecepcion(ahora.minusHours(20));
        recibida.setFechaPromesa(LocalDate.now().plusDays(4));
        recibida.setManoObra(BigDecimal.ZERO);
        historial(recibida, null, EstadoOrden.RECIBIDO, "Solicitud creada por el cliente.", ana, ahora.minusHours(20));
        ordenRepository.save(recibida);

        // Orden esperando aprobación de otro cliente
        OrdenServicio esperando = new OrdenServicio();
        esperando.setCodigo("OT-" + Year.now().getValue() + "-0158");
        esperando.setCliente(marco);
        esperando.setTecnico(lucia);
        esperando.setEquipo(aire);
        esperando.setEstado(EstadoOrden.ESPERANDO_APROBACION);
        esperando.setPrioridad(Prioridad.MEDIA);
        esperando.setFallaReportada("El aire enciende pero no enfría y bota agua por la unidad interior.");
        esperando.setDiagnostico("Falta de refrigerante y drenaje obstruido. Incluye recarga y limpieza.");
        esperando.setFechaRecepcion(ahora.minusDays(3));
        esperando.setFechaPromesa(LocalDate.now().plusDays(3));
        esperando.setManoObra(new BigDecimal("60.00"));
        recalcular(esperando);
        historial(esperando, null, EstadoOrden.RECIBIDO, "Solicitud creada por el cliente.", marco, ahora.minusDays(3));
        historial(esperando, EstadoOrden.RECIBIDO, EstadoOrden.DIAGNOSTICO, "Visita realizada.", lucia, ahora.minusDays(2));
        historial(esperando, EstadoOrden.DIAGNOSTICO, EstadoOrden.ESPERANDO_APROBACION, "Cotización enviada.", lucia, ahora.minusDays(2));
        ordenRepository.save(esperando);

        log.info("Datos demo listos: {} usuarios, {} equipos, {} órdenes.",
                usuarioRepository.count(), equipoRepository.count(), ordenRepository.count());
    }

    private Usuario usuario(String nombre, String email, String telefono, Rol rol) {
        Usuario usuario = new Usuario();
        usuario.setNombre(nombre);
        usuario.setEmail(email);
        usuario.setTelefono(telefono);
        usuario.setPasswordHash(passwordEncoder.encode(demoPassword));
        usuario.setRol(rol);
        usuario.setActivo(true);
        return usuarioRepository.save(usuario);
    }

    private TipoEquipo tipo(String nombre, String icono) {
        TipoEquipo tipo = new TipoEquipo();
        tipo.setNombre(nombre);
        tipo.setIcono(icono);
        return tipoEquipoRepository.save(tipo);
    }

    private Marca marca(String nombre) {
        Marca marca = new Marca();
        marca.setNombre(nombre);
        return marcaRepository.save(marca);
    }

    private Repuesto repuesto(String sku, String nombre, String categoria, int stock, int minimo, String precio) {
        Repuesto repuesto = new Repuesto();
        repuesto.setSku(sku);
        repuesto.setNombre(nombre);
        repuesto.setCategoria(categoria);
        repuesto.setStock(stock);
        repuesto.setStockMinimo(minimo);
        repuesto.setPrecio(new BigDecimal(precio));
        return repuestoRepository.save(repuesto);
    }

    private Equipo equipo(Usuario cliente, TipoEquipo tipo, Marca marca, String modelo, String serie,
                          LocalDate compra, String notas) {
        Equipo equipo = new Equipo();
        equipo.setCliente(cliente);
        equipo.setTipoEquipo(tipo);
        equipo.setMarca(marca);
        equipo.setModelo(modelo);
        equipo.setNumeroSerie(serie);
        equipo.setFechaCompra(compra);
        equipo.setNotas(notas);
        return equipoRepository.save(equipo);
    }

    private void detalle(OrdenServicio orden, Repuesto repuesto, int cantidad) {
        DetalleRepuesto detalle = new DetalleRepuesto();
        detalle.setOrden(orden);
        detalle.setRepuesto(repuesto);
        detalle.setCantidad(cantidad);
        detalle.setPrecioUnitario(repuesto.getPrecio());
        detalle.recalcularSubtotal();
        orden.getDetalles().add(detalle);
    }

    private void recalcular(OrdenServicio orden) {
        BigDecimal repuestos = orden.getDetalles().stream()
                .map(DetalleRepuesto::getSubtotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        orden.setTotal(repuestos.add(orden.getManoObra()));
    }

    private void pago(OrdenServicio orden, BigDecimal monto, Usuario admin,
                      LocalDateTime fecha, String referencia) {
        Pago pago = new Pago();
        pago.setOrden(orden);
        pago.setMonto(monto);
        pago.setMetodo(MetodoPago.TRANSFERENCIA);
        pago.setReferencia(referencia);
        pago.setFecha(fecha);
        pago.setRegistradoPor(admin);
        orden.getPagos().add(pago);
    }

    private void historial(OrdenServicio orden, EstadoOrden anterior, EstadoOrden nuevo,
                           String comentario, Usuario usuario, LocalDateTime fecha) {
        HistorialEstado historial = new HistorialEstado();
        historial.setOrden(orden);
        historial.setEstadoAnterior(anterior);
        historial.setEstadoNuevo(nuevo);
        historial.setComentario(comentario);
        historial.setUsuario(usuario);
        historial.setFecha(fecha);
        orden.getHistorial().add(historial);
    }
}
