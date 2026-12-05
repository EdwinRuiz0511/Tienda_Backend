package com.tienda.backend.dto;

import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
@JsonPropertyOrder({
        "idDetalleFac",
        "nombreProducto",
        "categoria",
        "precioUnitario",
        "cantProductos",
        "total",
        "idProducto",
        "idFactura",
        "idUsuario"
})

public class DetalleFacturaDTO {

    private Long idDetalleFac;

    @NotNull(message = "La cantidad de productos es obligatoria")
    @Positive(message = "La cantidad de productos debe ser mayor a cero")
    private Integer cantProductos;

    private BigDecimal total;                                                                                                // Este lo enviamos de vuelta, no lo recibe del frontend

    @NotNull(message = "El ID de la factura es obligatorio")
    private Integer idFactura;

    @NotNull(message = "El ID del producto es obligatorio")
    private Long idProducto;

    // CAMPO SOLO PARA MOSTRAR DATOS DE LA TABLA PRODUCTOS Y USUARIOS
    private Long idUsuario;
    private String nombreProducto;
    private String categoria;

    // Precio del producto al momento de la venta (lo guarda el detalle, no cambia si el producto cambia de precio)
    private BigDecimal precioUnitario;
}
