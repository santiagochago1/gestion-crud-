package com.inventarioescolar.repository;

import com.inventarioescolar.model.Producto;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ProductoRespository extends JpaRepository<Producto, Long> {
    boolean existsByNombre(String nombre);
}
