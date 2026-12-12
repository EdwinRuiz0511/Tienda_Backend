package com.tienda.backend.repository;

import com.tienda.backend.entity.CargaCsvEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface ICargaCsvRepository extends JpaRepository <CargaCsvEntity, Long> {

    // Trae la carga y su usuario en una sola consulta (el usuario ya viene cargado, sin pedirlo despues)
    @Query("SELECT c FROM CargaCsvEntity c LEFT JOIN FETCH c.usuarioEnt WHERE c.idCarga = :idCarga")
    Optional<CargaCsvEntity> findByIdConUsuario(@Param("idCarga") Long idCarga);
}
