package com.taller220.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "equipo", uniqueConstraints = {
        @UniqueConstraint(name = "uq_equipo_cliente_serie", columnNames = {"cliente_id", "numero_serie"})
})
@Getter
@Setter
@NoArgsConstructor
public class Equipo extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "cliente_id", nullable = false)
    private Usuario cliente;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "tipo_equipo_id", nullable = false)
    private TipoEquipo tipoEquipo;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "marca_id", nullable = false)
    private Marca marca;

    @Column(nullable = false, length = 120)
    private String modelo;

    @Column(name = "numero_serie", nullable = false, length = 80)
    private String numeroSerie;

    @Column(name = "fecha_compra")
    private LocalDate fechaCompra;

    @Column(name = "foto_url", length = 500)
    private String fotoUrl;

    @Column(length = 500)
    private String notas;

    @Column(nullable = false)
    private boolean activo = true;

    @OneToMany(mappedBy = "equipo", fetch = FetchType.LAZY)
    private List<OrdenServicio> ordenes = new ArrayList<>();
}
