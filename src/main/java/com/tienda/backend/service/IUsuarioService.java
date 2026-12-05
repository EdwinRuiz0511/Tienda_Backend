package com.tienda.backend.service;

import com.tienda.backend.dto.UsuarioDTO;
import com.tienda.backend.security.dtoSecurity.RegisterRequestDTO;

import java.util.List;

public interface IUsuarioService {

    //UsuarioDTO agregarUsuario(UsuarioDTO usuarioDto);

    void registrarUsuario(RegisterRequestDTO registerRequestDTO);

    List<UsuarioDTO> listarUsuarios();

    UsuarioDTO listarUsuariosConFacturasPorId(Long idUsuario);

    UsuarioDTO listarUsuariosConFacturasYDetallesPorId(Long idUsuario);

    UsuarioDTO actualizarUsuario(Long idUsuario, UsuarioDTO usuarioDto);

    void eliminarUsuario(Long idUsuario);

}