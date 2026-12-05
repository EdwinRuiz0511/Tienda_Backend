package com.tienda.backend.controller;

import com.tienda.backend.dto.ProductosDTO;
import com.tienda.backend.service.IProductoService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/producto")
public class ProductoController {

    @Autowired
    private IProductoService iProductoService;

    //--------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------

    @PostMapping("/upload")
    public ResponseEntity<Map<String, Object>> subirCsv(@RequestParam("archivoCsv") MultipartFile file) {
        Long idCarga = iProductoService.iniciarCargaCsv(file);
        return ResponseEntity.ok(Map.of("idSeguimiento", idCarga, "mensaje", "Carga iniciada, consultá el estado con el idSeguimiento"));
    }

    @PostMapping("/agregarProducto")
    public ResponseEntity<ProductosDTO> agregarProducto(@Valid @RequestBody ProductosDTO producto) {
        ProductosDTO productoDto = iProductoService.agregarProducto(producto);
        return ResponseEntity.ok(productoDto);
    }

    @GetMapping("/listarProductos")
    public ResponseEntity<List<ProductosDTO>> listarProductos() {
        List<ProductosDTO> listarProductos = iProductoService.listarProductos();
        return ResponseEntity.ok(listarProductos);
    }

    @PutMapping("/actualizarProducto/{idProducto}")
    public ResponseEntity<ProductosDTO> actualizarProducto(@PathVariable Long idProducto, @Valid @RequestBody ProductosDTO productosDto) {
        ProductosDTO productoActualizado = iProductoService.actualizarProducto(idProducto, productosDto);
        return ResponseEntity.ok(productoActualizado);
    }

    @DeleteMapping("/eliminarProducto/{idProducto}")
    public ResponseEntity<Void> eliminarProducto (@PathVariable Long idProducto) {
        iProductoService.eliminarProducto(idProducto);
       return ResponseEntity.noContent().build();
    }
}
