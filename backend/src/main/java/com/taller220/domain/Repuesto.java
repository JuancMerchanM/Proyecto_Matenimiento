package com.taller220.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "repuesto")
@Getter
@Setter
@NoArgsConstructor
public class Repuesto extends BaseEntity {

    @Column(nullable = false, unique = true, length = 40)
    private String sku;

    @Column(nullable = false, length = 160)
    private String nombre;

    @Column(length = 80)
    private String categoria;

    @Column(nullable = false)
    private int stock;

    @Column(name = "stock_minimo", nullable = false)
    private int stockMinimo;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal precio;

    @Column(nullable = false)
    private boolean activo = true;

    @Version
    @Column(nullable = false)
    private Long version;

    @OneToMany(mappedBy = "repuesto", fetch = FetchType.LAZY)
    private List<DetalleRepuesto> detalles = new ArrayList<>();

    public boolean tieneStock(int cantidad) {
        return stock >= cantidad;
    }
}
