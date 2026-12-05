package com.tienda.backend.service;

import com.tienda.backend.dto.FacturaDTO;


import java.util.List;

public interface IFacturaService {

    FacturaDTO agregarFactura(FacturaDTO facturaDto);

    List<FacturaDTO> listarFacturasDto();

    FacturaDTO actualizarFactura(Integer idFactura, FacturaDTO facturaDto);

    void eliminarFactura(Integer idFactura);
}
