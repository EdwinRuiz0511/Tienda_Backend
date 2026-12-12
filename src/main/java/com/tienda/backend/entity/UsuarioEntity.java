package com.tienda.backend.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.HashSet;
import java.util.Set;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "usuario")
public class UsuarioEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "idUsuario")
    private Long idUsuario; //PK

    @Column(name = "nombre", nullable = false)
    private String nombre;

    @Column(name = "apellido", nullable = false)
    private String apellido;

    @Column(name = "sexo", nullable = false)
    private String sexo;

    @Column(name = "telefono", nullable = false)
    private String telefono;

    //Campos para Login
    @Column(name = "username", unique = true, nullable = false)
    private String username;

    @Column(name = "password", nullable = false)
    private String password;

    // Relaciones ------------------------------------------------------------------------------------------------------

    // Relacion con la tabla FacturaEntity
    @OneToMany(mappedBy = "usuarioEnt", fetch = FetchType.LAZY)
    @JsonIgnore
    Set<FacturaEntity> listaDeFacturas = new HashSet<>();

    //Relacion con la tabla RolEntity
    @ManyToOne(fetch = FetchType.EAGER)                                                                                 // EAGER a proposito: el rol se usa en cada peticion (autenticacion) y en todo mapeo de usuarios.Ademas, es un solo objeto de una tabla chica, asi que traerlo siempre cuesta casi nada.
    @JoinColumn(name = "idRol", nullable = false) //FK
    private RolEntity rolEnt;
}

