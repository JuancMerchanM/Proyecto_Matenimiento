package com.taller220.domain;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class EstadoOrdenTest {

    @Test
    @DisplayName("El flujo feliz permite llegar de RECIBIDO a CERRADO")
    void flujoFeliz() {
        EstadoOrden estado = EstadoOrden.RECIBIDO;
        for (EstadoOrden siguiente : new EstadoOrden[]{
                EstadoOrden.DIAGNOSTICO,
                EstadoOrden.ESPERANDO_APROBACION,
                EstadoOrden.APROBADO,
                EstadoOrden.EN_REPARACION,
                EstadoOrden.LISTO,
                EstadoOrden.ENTREGADO,
                EstadoOrden.CERRADO}) {
            assertThat(estado.puedeTransicionarA(siguiente))
                    .as("%s -> %s", estado, siguiente)
                    .isTrue();
            estado = siguiente;
        }
        assertThat(estado.esFinal()).isTrue();
    }

    @Test
    @DisplayName("No se puede saltar de RECIBIDO a LISTO ni reabrir una orden cerrada")
    void transicionesInvalidas() {
        assertThat(EstadoOrden.RECIBIDO.puedeTransicionarA(EstadoOrden.LISTO)).isFalse();
        assertThat(EstadoOrden.CERRADO.transiciones()).isEmpty();
        assertThat(EstadoOrden.CANCELADO.puedeTransicionarA(EstadoOrden.RECIBIDO)).isFalse();
        assertThat(EstadoOrden.LISTO.puedeTransicionarA(EstadoOrden.CANCELADO)).isFalse();
    }

    @Test
    @DisplayName("Solo los estados en curso admiten edición técnica")
    void edicionTecnica() {
        assertThat(EstadoOrden.RECIBIDO.permiteEdicionTecnica()).isTrue();
        assertThat(EstadoOrden.EN_REPARACION.permiteEdicionTecnica()).isTrue();
        assertThat(EstadoOrden.LISTO.permiteEdicionTecnica()).isFalse();
        assertThat(EstadoOrden.CERRADO.permiteEdicionTecnica()).isFalse();
    }
}
