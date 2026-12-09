package com.tienda.backend.controller;

import com.tienda.backend.dto.DetalleFacturaDTO;
import com.tienda.backend.service.IDetalleFacturaService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/detalles-factura")
@RequiredArgsConstructor
public class DetalleFacturaController {

    private final IDetalleFacturaService iDetalleFacturaService;

    //--------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------

    //  Crear detalle de factura
    @PostMapping
    public ResponseEntity<DetalleFacturaDTO> agregarDetalleFactura(@Valid @RequestBody DetalleFacturaDTO detalle) {
        DetalleFacturaDTO detalleFacturaDto = iDetalleFacturaService.agregarDetalleFactura(detalle);
        return ResponseEntity.ok(detalleFacturaDto);
    }

    @PostMapping("/lista")
    public ResponseEntity<List<DetalleFacturaDTO>> agregarListaDetallesFactura(@Valid @RequestBody List<DetalleFacturaDTO> lista) {
        List<DetalleFacturaDTO> respuesta = iDetalleFacturaService.agregarListaDetallesFactura(lista);
        return ResponseEntity.ok(respuesta);
    }
}
