package com.inventarioescolar.model;

import com.inventarioescolar.model.EnumClass.Estado;
import jakarta.persistence.*;
import lombok.*;

import java.util.List;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor

public class Producto {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "nombre", nullable = false, unique = true)
    private String nombre;
    
    private String ubicacion;

    @ManyToOne
    @JoinColumn(name = "categoria_id")
    private Categoria categoria;

    @OneToMany(mappedBy = "producto", cascade = CascadeType.ALL)
    private List<Prestamo> prestamos;

    private Integer cantDisponible ;
    private Integer cantOcupada;
    private Integer cantAveriada;
    private Integer cantEnReparacion;
    private Integer cantTotal;


    public int getCantidadTotalCalculada() {
        return (cantDisponible != null ? cantDisponible : 0) +
                (cantOcupada != null ? cantOcupada : 0) +
                (cantAveriada != null ? cantAveriada : 0) +
                (cantEnReparacion != null ? cantEnReparacion : 0);
    }



}
