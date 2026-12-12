package com.tienda.backend.controller;

import com.tienda.backend.dto.FacturaDTO;
import com.tienda.backend.service.IFacturaService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/facturas")
@RequiredArgsConstructor
public class FacturaController {

    private final IFacturaService iFacturaService;

    //--------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------

    @PostMapping
    public ResponseEntity<FacturaDTO> agregarFactura(@Valid @RequestBody FacturaDTO facturaDto) {
        FacturaDTO agregarFactura = iFacturaService.agregarFactura(facturaDto);
        return ResponseEntity.ok(agregarFactura);
    }

    @GetMapping
    public ResponseEntity<List<FacturaDTO>> listarFacturas() {
        List<FacturaDTO> facturaDto = iFacturaService.listarFacturasDto();
        return ResponseEntity.ok(facturaDto);
    }

    @PutMapping("/{idFactura}")
    public ResponseEntity<FacturaDTO> actualizarFactura (@PathVariable Integer idFactura, @Valid @RequestBody FacturaDTO facturaDto) {
        FacturaDTO facturaActualizada  = iFacturaService.actualizarFactura(idFactura, facturaDto);
        return ResponseEntity.ok(facturaActualizada);
    }

    @DeleteMapping("/{idFactura}")
    public ResponseEntity<Void> eliminarFactura(@PathVariable Integer idFactura) {
        iFacturaService.eliminarFactura(idFactura);
        return ResponseEntity.noContent().build();
    }
}
