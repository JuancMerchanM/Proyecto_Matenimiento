package com.taller220.web;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.taller220.domain.Equipo;
import com.taller220.domain.Marca;
import com.taller220.domain.Repuesto;
import com.taller220.domain.Rol;
import com.taller220.domain.TipoEquipo;
import com.taller220.domain.Usuario;
import com.taller220.repository.EquipoRepository;
import com.taller220.repository.MarcaRepository;
import com.taller220.repository.RepuestoRepository;
import com.taller220.repository.TipoEquipoRepository;
import com.taller220.repository.UsuarioRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class ApiFlowIntegrationTest {

    private static final String PASSWORD = "Demo1234!";

    @Autowired
    private MockMvc mvc;

    @Autowired
    private ObjectMapper json;

    @Autowired
    private PasswordEncoder encoder;

    @Autowired
    private UsuarioRepository usuarios;

    @Autowired
    private TipoEquipoRepository tipos;

    @Autowired
    private MarcaRepository marcas;

    @Autowired
    private EquipoRepository equipos;

    @Autowired
    private RepuestoRepository repuestos;

    private Long equipoClienteId;
    private Long equipoOtroId;
    private Long repuestoId;
    private Long tecnicoId;

    @BeforeEach
    void prepararDatos() {
        Usuario admin = usuario("Admin Taller", "admin@test.ec", Rol.ADMIN);
        Usuario tecnico = usuario("Carlos Mera", "tecnico@test.ec", Rol.TECNICO);
        Usuario cliente = usuario("Ana Torres", "cliente@test.ec", Rol.CLIENTE);
        Usuario otro = usuario("Marco Salas", "otro@test.ec", Rol.CLIENTE);
        tecnicoId = tecnico.getId();

        TipoEquipo tipo = new TipoEquipo();
        tipo.setNombre("Refrigeración");
        tipo.setIcono("fridge");
        tipos.save(tipo);

        Marca marca = new Marca();
        marca.setNombre("Samsung");
        marcas.save(marca);

        equipoClienteId = equipo(cliente, tipo, marca, "RT38", "SERIE-A").getId();
        equipoOtroId = equipo(otro, tipo, marca, "RT40", "SERIE-B").getId();

        Repuesto repuesto = new Repuesto();
        repuesto.setSku("REP-TEST");
        repuesto.setNombre("Correa de prueba");
        repuesto.setCategoria("Lavado");
        repuesto.setStock(5);
        repuesto.setStockMinimo(2);
        repuesto.setPrecio(new BigDecimal("10.00"));
        repuestos.save(repuesto);
        repuestoId = repuesto.getId();

        assertThat(admin.getId()).isNotNull();
    }

    @Test
    @DisplayName("Sin token la API responde 401 y con credenciales inválidas también")
    void autenticacionObligatoria() throws Exception {
        mvc.perform(get("/api/v1/ordenes"))
                .andExpect(status().isUnauthorized());

        mvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"cliente@test.ec\",\"password\":\"incorrecta\"}"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.detail").value("Correo o contraseña incorrectos."));
    }

    @Test
    @DisplayName("Flujo completo: solicitud, diagnóstico, aprobación, pago, entrega y calificación")
    void flujoCompletoDeUnaOrden() throws Exception {
        String tokenCliente = token("cliente@test.ec");
        String tokenTecnico = token("tecnico@test.ec");
        String tokenAdmin = token("admin@test.ec");

        JsonNode creada = json.readTree(mvc.perform(post("/api/v1/ordenes")
                        .header("Authorization", "Bearer " + tokenCliente)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"equipoId":%d,"fallaReportada":"No enfría y hace ruido al arrancar.","prioridad":"ALTA"}
                                """.formatted(equipoClienteId)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.estado").value("RECIBIDO"))
                .andExpect(jsonPath("$.cliente.email").value("cliente@test.ec"))
                .andReturn().getResponse().getContentAsString());

        long ordenId = creada.get("id").asLong();
        assertThat(creada.get("codigo").asText()).startsWith("OT-");
        assertThat(decimal(creada, "total")).isEqualByComparingTo("0");

        mvc.perform(patch("/api/v1/ordenes/" + ordenId + "/asignacion")
                        .header("Authorization", "Bearer " + tokenAdmin)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"tecnicoId\":%d,\"fechaPromesa\":\"2026-12-05\"}".formatted(tecnicoId)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.tecnico.email").value("tecnico@test.ec"));

        JsonNode diagnosticada = json.readTree(mvc.perform(put("/api/v1/ordenes/" + ordenId + "/diagnostico")
                        .header("Authorization", "Bearer " + tokenTecnico)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"diagnostico\":\"Correa vencida. Se reemplaza.\",\"manoObra\":40.00}"))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString());
        assertThat(decimal(diagnosticada, "total")).isEqualByComparingTo("40.00");

        JsonNode conRepuesto = json.readTree(mvc.perform(post("/api/v1/ordenes/" + ordenId + "/repuestos")
                        .header("Authorization", "Bearer " + tokenTecnico)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"repuestoId\":%d,\"cantidad\":2}".formatted(repuestoId)))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString());
        assertThat(decimal(conRepuesto, "total")).isEqualByComparingTo("60.00");
        assertThat(decimal(conRepuesto, "saldo")).isEqualByComparingTo("60.00");
        assertThat(conRepuesto.get("detalles")).hasSize(1);

        assertThat(repuestos.findById(repuestoId).orElseThrow().getStock()).isEqualTo(3);

        mvc.perform(post("/api/v1/ordenes/" + ordenId + "/transiciones")
                        .header("Authorization", "Bearer " + tokenTecnico)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"estado\":\"DIAGNOSTICO\",\"comentario\":\"Revisión iniciada.\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.estado").value("DIAGNOSTICO"));

        mvc.perform(post("/api/v1/ordenes/" + ordenId + "/transiciones")
                        .header("Authorization", "Bearer " + tokenTecnico)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"estado\":\"ESPERANDO_APROBACION\",\"comentario\":\"Cotización enviada.\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.estado").value("ESPERANDO_APROBACION"));

        // El técnico no puede aprobar su propia cotización.
        mvc.perform(post("/api/v1/ordenes/" + ordenId + "/transiciones")
                        .header("Authorization", "Bearer " + tokenTecnico)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"estado\":\"APROBADO\"}"))
                .andExpect(status().isForbidden());

        mvc.perform(post("/api/v1/ordenes/" + ordenId + "/transiciones")
                        .header("Authorization", "Bearer " + tokenCliente)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"estado\":\"APROBADO\",\"comentario\":\"Apruebo la cotización.\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.estado").value("APROBADO"));

        mvc.perform(post("/api/v1/ordenes/" + ordenId + "/transiciones")
                        .header("Authorization", "Bearer " + tokenTecnico)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"estado\":\"EN_REPARACION\"}"))
                .andExpect(status().isOk());

        mvc.perform(post("/api/v1/ordenes/" + ordenId + "/transiciones")
                        .header("Authorization", "Bearer " + tokenTecnico)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"estado\":\"LISTO\"}"))
                .andExpect(status().isOk());

        // Transición inválida desde LISTO.
        mvc.perform(post("/api/v1/ordenes/" + ordenId + "/transiciones")
                        .header("Authorization", "Bearer " + tokenTecnico)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"estado\":\"EN_REPARACION\"}"))
                .andExpect(status().isConflict());

        // El cliente no registra pagos.
        mvc.perform(post("/api/v1/ordenes/" + ordenId + "/pagos")
                        .header("Authorization", "Bearer " + tokenCliente)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"monto\":10.00,\"metodo\":\"EFECTIVO\"}"))
                .andExpect(status().isForbidden());

        // Pago mayor al saldo.
        mvc.perform(post("/api/v1/ordenes/" + ordenId + "/pagos")
                        .header("Authorization", "Bearer " + tokenAdmin)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"monto\":100.00,\"metodo\":\"TARJETA\"}"))
                .andExpect(status().isBadRequest());

        JsonNode pagada = json.readTree(mvc.perform(post("/api/v1/ordenes/" + ordenId + "/pagos")
                        .header("Authorization", "Bearer " + tokenAdmin)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"monto\":60.00,\"metodo\":\"TARJETA\",\"referencia\":\"E2E-1\"}"))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString());
        assertThat(decimal(pagada, "saldo")).isEqualByComparingTo("0");

        mvc.perform(post("/api/v1/ordenes/" + ordenId + "/transiciones")
                        .header("Authorization", "Bearer " + tokenAdmin)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"estado\":\"ENTREGADO\",\"comentario\":\"Equipo entregado.\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.estado").value("ENTREGADO"));

        mvc.perform(post("/api/v1/ordenes/" + ordenId + "/calificacion")
                        .header("Authorization", "Bearer " + tokenCliente)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"puntuacion\":5,\"comentario\":\"Excelente servicio.\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.estado").value("CERRADO"))
                .andExpect(jsonPath("$.calificacion.puntuacion").value(5));

        mvc.perform(get("/api/v1/ordenes/" + ordenId + "/historial")
                        .header("Authorization", "Bearer " + tokenCliente))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].estadoNuevo").value("RECIBIDO"))
                .andExpect(jsonPath("$[?(@.estadoNuevo == 'CERRADO')]").exists());

        // El cliente solo ve sus propias órdenes.
        mvc.perform(get("/api/v1/ordenes")
                        .header("Authorization", "Bearer " + tokenCliente))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalElements").value(1));
    }

    @Test
    @DisplayName("Un cliente no puede ver la orden de otro cliente")
    void accesoCruzadoEntreClientes() throws Exception {
        String tokenOtro = token("otro@test.ec");
        String tokenCliente = token("cliente@test.ec");

        JsonNode creada = json.readTree(mvc.perform(post("/api/v1/ordenes")
                        .header("Authorization", "Bearer " + tokenOtro)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"equipoId":%d,"fallaReportada":"El aire no enfría.","prioridad":"MEDIA"}
                                """.formatted(equipoOtroId)))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString());

        long ordenAjena = creada.get("id").asLong();

        mvc.perform(get("/api/v1/ordenes/" + ordenAjena)
                        .header("Authorization", "Bearer " + tokenCliente))
                .andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("No se agregan repuestos sin stock suficiente")
    void stockInsuficiente() throws Exception {
        String tokenCliente = token("cliente@test.ec");
        String tokenTecnico = token("tecnico@test.ec");
        String tokenAdmin = token("admin@test.ec");

        JsonNode creada = json.readTree(mvc.perform(post("/api/v1/ordenes")
                        .header("Authorization", "Bearer " + tokenCliente)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"equipoId":%d,"fallaReportada":"Prueba de stock.","prioridad":"BAJA"}
                                """.formatted(equipoClienteId)))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString());

        long ordenId = creada.get("id").asLong();

        mvc.perform(patch("/api/v1/ordenes/" + ordenId + "/asignacion")
                        .header("Authorization", "Bearer " + tokenAdmin)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"tecnicoId\":%d}".formatted(tecnicoId)))
                .andExpect(status().isOk());

        mvc.perform(post("/api/v1/ordenes/" + ordenId + "/repuestos")
                        .header("Authorization", "Bearer " + tokenTecnico)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"repuestoId\":%d,\"cantidad\":99}".formatted(repuestoId)))
                .andExpect(status().isConflict());

        assertThat(repuestos.findById(repuestoId).orElseThrow().getStock()).isEqualTo(5);
    }

    private Usuario usuario(String nombre, String email, Rol rol) {
        Usuario usuario = new Usuario();
        usuario.setNombre(nombre);
        usuario.setEmail(email);
        usuario.setPasswordHash(encoder.encode(PASSWORD));
        usuario.setRol(rol);
        usuario.setActivo(true);
        return usuarios.save(usuario);
    }

    private Equipo equipo(Usuario cliente, TipoEquipo tipo, Marca marca, String modelo, String serie) {
        Equipo equipo = new Equipo();
        equipo.setCliente(cliente);
        equipo.setTipoEquipo(tipo);
        equipo.setMarca(marca);
        equipo.setModelo(modelo);
        equipo.setNumeroSerie(serie);
        return equipos.save(equipo);
    }

    private String token(String email) throws Exception {
        String body = mvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"%s\",\"password\":\"%s\"}".formatted(email, PASSWORD)))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        return json.readTree(body).get("accessToken").asText();
    }

    private BigDecimal decimal(JsonNode nodo, String campo) {
        return new BigDecimal(nodo.get(campo).asText());
    }
}
