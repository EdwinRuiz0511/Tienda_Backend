package com.tienda.backend.controller;

import com.tienda.backend.dto.UsuarioDTO;
import com.tienda.backend.service.IUsuarioService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;


@RestController
@RequestMapping ("/usuarios")
@RequiredArgsConstructor
public class UsuarioController {

    private final IUsuarioService iUsuarioService;

    //--------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------

//    @PostMapping ("/agregarUsuario")
//    public ResponseEntity<UsuarioDTO> guardarUsuario(@RequestBody UsuarioDTO usuarioDto){
//        return ResponseEntity.ok().body(usuarioService.agregarUsuario(usuarioDto));
//    }

    @GetMapping
    public ResponseEntity<List<UsuarioDTO>> listarUsuarios() {
        List<UsuarioDTO> usuarioDTOS = iUsuarioService.listarUsuarios();
        return ResponseEntity.ok(usuarioDTOS);
    }

    @GetMapping("/{idUsuario}/facturas")
    public ResponseEntity<UsuarioDTO> listarUsuariosConFacturasPorId(@PathVariable Long idUsuario) {
        UsuarioDTO usuarioDto = iUsuarioService.listarUsuariosConFacturasPorId(idUsuario);
        return ResponseEntity.ok(usuarioDto);
    }

    @GetMapping("/{idUsuario}/facturas/detalles")
    public ResponseEntity<UsuarioDTO> listarUsuariosConFacturasYDetallesPorId(@PathVariable Long idUsuario) {
       UsuarioDTO usuarioDto = iUsuarioService.listarUsuariosConFacturasYDetallesPorId(idUsuario);
       return ResponseEntity.ok(usuarioDto);
    }

    @PutMapping("/{idUsuario}")
    public ResponseEntity<UsuarioDTO> actualizarUsuario(@PathVariable Long idUsuario, @Valid @RequestBody UsuarioDTO usuarioDto) {
        UsuarioDTO usuarioActualizado = iUsuarioService.actualizarUsuario(idUsuario, usuarioDto);
        return  ResponseEntity.ok(usuarioActualizado);
    }

    @DeleteMapping("/{idUsuario}")
    public ResponseEntity<Void> eliminarUsuario (@PathVariable Long idUsuario) {
        iUsuarioService.eliminarUsuario(idUsuario);
        return ResponseEntity.noContent().build();
    }
}
