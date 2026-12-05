package com.tienda.backend.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "detalle_factura")
public class DetalleFacturaEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "idDetalleFactura")
    private Long idDetalleFac;

    @Column(name = "cantProductos", nullable = false)
    private Integer cantProductos;

    @Column(name = "total", nullable = false, precision = 15, scale = 2)
    private BigDecimal total;

    @Column(name = "precioUnitario", nullable = false, precision = 15, scale = 2)
    private BigDecimal precioUnitario;

    // Relaciones: ------------------------------------------------------------------------------------------------------------------------

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "idFactura", nullable = false) //FK
    private FacturaEntity facturaEnt;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "idProductos", nullable = false) //Fk
    private ProductosEntity productosEnt;

    //Esta es la que lidera porque es de muchos a uno
}
