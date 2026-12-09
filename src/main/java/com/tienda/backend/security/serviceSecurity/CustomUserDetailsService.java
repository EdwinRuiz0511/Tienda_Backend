package com.tienda.backend.security.serviceSecurity;

import com.tienda.backend.entity.UsuarioEntity;
import com.tienda.backend.repository.IUsuarioRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class CustomUserDetailsService implements UserDetailsService {

    private final IUsuarioRepository iUsuarioRepository;

    //--------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------

    // Carga un usuario desde la base de datos para el proceso de autenticación (login)
    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {

        UsuarioEntity usuarioEnt = iUsuarioRepository.findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException("Usuario no encontrado con el username: " + username));

        log.info("Usuario encontrado: {}", usuarioEnt.getUsername());

        return User.builder()
                .username(usuarioEnt.getUsername())
                .password(usuarioEnt.getPassword())
                .roles(usuarioEnt.getRolEnt().getNombreRol()) // ADMIN, USER
                .build();
    }
}

