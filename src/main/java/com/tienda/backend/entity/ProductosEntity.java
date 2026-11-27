package com.tienda.backend.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.HashSet;
import java.util.Set;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "productos")
public class ProductosEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_Productos")
    private Long id_Producto;

    @Column(name = "nombreProducto", unique = true, nullable = false)
    private String nombreProducto;

    @Column(name = "precio", nullable = false, precision = 15, scale = 2)
    private BigDecimal precio;

    @Column(name = "categoria", nullable = false)
    private String categoria;

    @OneToMany(mappedBy = "productosEnt", fetch = FetchType.LAZY)
    @JsonIgnore
    private Set<DetalleFacturaEntity> listaDetalleFacturaEnt = new HashSet<>();
}
