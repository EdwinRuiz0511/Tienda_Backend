package com.tienda.backend.service;

import com.tienda.backend.dto.ProductosDTO;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

public interface IProductoService {

    Long iniciarCargaCsv(MultipartFile file);

    ProductosDTO agregarProducto(ProductosDTO productosDto);

    List<ProductosDTO> listarProductos();

    ProductosDTO actualizarProducto(Long idProducto, ProductosDTO productosDto);

    void eliminarProducto(Long idProducto);
}
