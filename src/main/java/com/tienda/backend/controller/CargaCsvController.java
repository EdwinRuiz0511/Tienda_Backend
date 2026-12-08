package com.tienda.backend.controller;

import com.tienda.backend.dto.CargaCsvDTO;
import com.tienda.backend.service.ICargaCsvService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/productos/importaciones")
public class CargaCsvController {

    @Autowired
    private ICargaCsvService iCargaCsvService;

    @GetMapping("/{idCarga}")
    public ResponseEntity<CargaCsvDTO> consultarEstado(@PathVariable Long idCarga) {
        CargaCsvDTO cargaCsvDto = iCargaCsvService.consultarEstado(idCarga);
        return ResponseEntity.ok(cargaCsvDto);
    }
}
