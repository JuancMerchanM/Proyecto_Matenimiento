package com.taller220.domain;

import java.util.Set;

public enum EstadoOrden {
    RECIBIDO,
    DIAGNOSTICO,
    ESPERANDO_APROBACION,
    APROBADO,
    EN_REPARACION,
    LISTO,
    ENTREGADO,
    CERRADO,
    RECHAZADO,
    CANCELADO;

    public boolean puedeTransicionarA(EstadoOrden destino) {
        return transiciones().contains(destino);
    }

    public Set<EstadoOrden> transiciones() {
        return switch (this) {
            case RECIBIDO -> Set.of(DIAGNOSTICO, CANCELADO);
            case DIAGNOSTICO -> Set.of(ESPERANDO_APROBACION, CANCELADO);
            case ESPERANDO_APROBACION -> Set.of(APROBADO, RECHAZADO, CANCELADO);
            case APROBADO -> Set.of(EN_REPARACION, CANCELADO);
            case EN_REPARACION -> Set.of(LISTO, CANCELADO);
            case LISTO -> Set.of(ENTREGADO);
            case ENTREGADO -> Set.of(CERRADO);
            case CERRADO, RECHAZADO, CANCELADO -> Set.of();
        };
    }

    public boolean esFinal() {
        return this == CERRADO || this == RECHAZADO || this == CANCELADO;
    }

    public boolean permiteEdicionTecnica() {
        return this == RECIBIDO || this == DIAGNOSTICO || this == ESPERANDO_APROBACION
                || this == APROBADO || this == EN_REPARACION;
    }
}
