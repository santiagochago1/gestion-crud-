package com.inventarioescolar.model;

import jakarta.persistence.*;
import lombok.*;

import java.util.List;


@Entity
@Getter
@Setter
@NoArgsConstructor
public class Usuario {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String usuario;

    // Aquí le decimos: "En Java es contrasenia, pero en la DB busca contrasena"
    @Column(name = "contrasena")
    private String contrasenia;

    private String rol = "USER";

    @OneToMany(mappedBy = "usuario", cascade = CascadeType.ALL)
    private List<Prestamo> prestamos;


}
