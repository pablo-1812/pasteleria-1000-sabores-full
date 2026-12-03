package com.duoc.pasteleria.models.entities;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/** Tabla 4: boleta. Una compra de un usuario (FK usuario_id). Sus líneas están en detalle_boleta. */
@Entity
@Table(name = "boleta")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Boleta {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "usuario_id", nullable = false)
    private Usuario usuario;

    @Column(nullable = false)
    private LocalDateTime fecha;

    /** Suma de los subtotales de los detalles. */
    @Column(nullable = false)
    private Integer subtotal;

    /** Monto descontado por el cupón (0 si no hay cupón). */
    @Column(nullable = false)
    private Integer descuento;

    /** Lo que se paga: subtotal - descuento. */
    @Column(nullable = false)
    private Integer total;

    /** Código del cupón usado (FELICES50, DULCE10, MILSABORES) o null. */
    @Column(length = 20)
    private String cupon;

    /** PAGADA o ANULADA (ver enum EstadoBoleta). */
    @Column(nullable = false, length = 10)
    private String estado;

    /** Al borrar una boleta se borran también sus detalles. */
    @OneToMany(mappedBy = "boleta", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("id ASC")
    @Builder.Default
    private List<DetalleBoleta> detalles = new ArrayList<>();

    public void agregarDetalle(DetalleBoleta detalle) {
        detalle.setBoleta(this);
        detalles.add(detalle);
    }

    /** Recalcula subtotal, descuento (según el cupón) y total a partir de los detalles. */
    public void recalcularTotal() {
        subtotal = detalles.stream().mapToInt(DetalleBoleta::getSubtotal).sum();
        descuento = Cupon.buscar(cupon).map(c -> c.calcularDescuento(subtotal)).orElse(0);
        total = subtotal - descuento;
    }
}
