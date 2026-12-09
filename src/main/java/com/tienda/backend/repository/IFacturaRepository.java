package com.tienda.backend.repository;

import com.tienda.backend.entity.FacturaEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Repository
public interface IFacturaRepository extends JpaRepository <FacturaEntity, Integer> {

    /**
     * Suma un monto al total de la factura directamente en la BD (UPDATE atomico).
     *
     * Por que existe: si el total se leyera en Java, se sumara y se reescribiera, dos peticiones
     * simultaneas sobre la misma factura podrian pisarse y perder una suma. Aqui la suma la hace
     * MySQL con el valor que tiene en ese instante, y bloquea la fila hasta terminar la transaccion.
     * COALESCE trata un total null (filas viejas) como cero.
     *
     * @param idFactura    identificador de la factura
     * @param monto valor a sumar al total actual (precision 15, scale 2)
     */
    @Modifying
    @Transactional
    @Query("UPDATE FacturaEntity f SET f.totalFactura = COALESCE(f.totalFactura, 0) + :monto WHERE f.idFactura = :idFactura")
    void sumarAlTotal(@Param("idFactura") Integer idFactura, @Param("monto") BigDecimal monto);

    /**
     * Obtiene TODAS las facturas registradas en el sistema, pero trayendo de una sola vez
     * la información del usuario asociado a cada una.
     * El JOIN FETCH es clave aquí: evita el problema de las consultas N+1. Sin él,
     * al iterar las facturas en Java, Hibernate haría una consulta adicional a la BD
     * por cada factura solo para buscar su usuario.
     * Uso típico: Endpoint exclusivo para ADMIN que necesita ver el historial global de ventas.
     */

    @Query("SELECT f FROM FacturaEntity f JOIN FETCH f.usuarioEnt")
    List<FacturaEntity> findAllConUsuario();

    /**
     * Obtiene SOLO las facturas que pertenecen a un usuario específico, identificado por su 'username'.
     * También utiliza JOIN FETCH para traer los datos del usuario en la misma consulta (evitando N+1).
     *La diferencia con el método anterior es el WHERE: aquí filtramos por 'u.username = :username'.
     * (Se usa el alias 'u' asignado al JOIN FETCH para poder referenciar sus campos en el WHERE).
     *Uso típico: Endpoint para que un cliente (rol USER) consulte su propio historial de compras.
     */

    @Query("SELECT f FROM FacturaEntity f JOIN FETCH f.usuarioEnt u WHERE u.username = :username")
    List<FacturaEntity> findAllConUsuarioPorUsername(@Param("username") String username);

}
