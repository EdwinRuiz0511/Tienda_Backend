package com.tienda.backend.repository;

import com.tienda.backend.entity.UsuarioEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface IUsuarioRepository extends JpaRepository <UsuarioEntity, Long> {

    Optional<UsuarioEntity> findByUsername(String username);

    // Trae usuario + facturas en una sola consulta
    @Query("SELECT u FROM UsuarioEntity u LEFT JOIN FETCH u.listaDeFacturas WHERE u.idUsuario = :idUsuario")
    Optional<UsuarioEntity> findByIdConFacturas(@Param("idUsuario") Long idUsuario);

    // Trae usuario + facturas + detalles en una sola consulta
    @Query("SELECT DISTINCT u FROM UsuarioEntity u " +
            "LEFT JOIN FETCH u.listaDeFacturas f " +
            "LEFT JOIN FETCH f.listaDetallesFacturas d " +
            "LEFT JOIN FETCH d.productosEnt " +
            "WHERE u.idUsuario = :idUsuario")
    Optional<UsuarioEntity> findByIdConFacturasYDetalles(@Param("idUsuario") Long idUsuario);
}
