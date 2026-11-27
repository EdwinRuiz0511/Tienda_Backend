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
    @Column(name = "Id_DetalleFactura")
    private Long id_DetalleFac;

    @Column(name = "cant_Productos", nullable = false)
    private int cantProductos;

    @Column(name = "total", nullable = false, precision = 15, scale = 2)
    private BigDecimal total;

    @Column(name = "precio_unitario", nullable = false, precision = 15, scale = 2)
    private BigDecimal precioUnitario;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "id_Factura", nullable = false) //FK
    private FacturaEntity facturaEnt;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "id_Productos", nullable = false) //Fk
    private ProductosEntity productosEnt;


    //Esta es la que lidera porque es de muchos a uno
}
