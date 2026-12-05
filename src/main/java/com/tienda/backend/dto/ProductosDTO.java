package com.tienda.backend.dto;

import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
@JsonPropertyOrder({
        "idProducto",
        "nombreProducto",
        "categoria",
        "precio"
})

public class ProductosDTO {

    private Long idProducto;

    @NotBlank(message = "El nombre del producto es obligatorio")
    private String nombreProducto;

    @NotNull(message = "El precio es obligatorio")
    @Positive(message = "El precio debe ser mayor a cero")
    @Digits(integer = 13, fraction = 2, message = "El precio admite como maximo 13 enteros y 2 decimales")
    private BigDecimal precio;

    @NotBlank(message = "La categoria es obligatoria")
    private String categoria;
}
