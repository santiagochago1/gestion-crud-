package com.inventarioescolar.service;

import com.inventarioescolar.model.Producto;
import com.inventarioescolar.repository.ProductoRespository;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ProductoService {

    @Autowired
    private ProductoRespository productoRespository;

    public List<Producto> listar() {
        return productoRespository.findAll();
    }

    // Método privado para evitar que el inventario tenga números negativos
    private void validarCantidades(Producto p) {
        // Validamos cada campo asegurándonos de que si es nulo, se trate como 0
        int disponible = (p.getCantDisponible() != null) ? p.getCantDisponible() : 0;
        int averiada = (p.getCantAveriada() != null) ? p.getCantAveriada() : 0;
        int ocupada = (p.getCantOcupada() != null) ? p.getCantOcupada() : 0;
        int reparacion = (p.getCantEnReparacion() != null) ? p.getCantEnReparacion() : 0;

        if (disponible < 0 || averiada < 0 || ocupada < 0 || reparacion < 0) {
            throw new RuntimeException("Las cantidades no pueden ser negativas.");
        }
    }

    @Transactional
    public void guardar(Producto producto) {
        // 1. Tus validaciones de cantidades anteriores
        validarCantidades(producto);

        // 2. ¡NUEVA VALIDACIÓN!: Verificar nombre duplicado
        // Solo validamos si es un producto NUEVO (id es nulo)
        if (producto.getId() == null) {
            if (productoRespository.existsByNombre(producto.getNombre())) {
                throw new RuntimeException("Ya existe un producto registrado con el nombre: " + producto.getNombre());
            }
        } else {
            // Si estamos EDITANDO, hay que verificar que no cambie el nombre al de OTRO producto existente
            Producto productoActual = productoRespository.findById(producto.getId()).orElse(null);
            if (productoActual != null && !productoActual.getNombre().equalsIgnoreCase(producto.getNombre())) {
                if (productoRespository.existsByNombre(producto.getNombre())) {
                    throw new RuntimeException("No puedes usar ese nombre porque ya pertenece a otro producto.");
                }
            }
        }

        // 3. Tu lógica existente de calcular el total y guardar
        int suma = producto.getCantidadTotalCalculada();
        producto.setCantTotal(suma);

        if (producto.getId() != null) {
            productoRespository.findById(producto.getId()).ifPresent(productoBD -> {
                productoBD.setNombre(producto.getNombre());
                productoBD.setUbicacion(producto.getUbicacion());
                productoBD.setCantDisponible(producto.getCantDisponible());
                productoBD.setCantAveriada(producto.getCantAveriada());
                productoBD.setCantOcupada(producto.getCantOcupada());
                productoBD.setCantEnReparacion(producto.getCantEnReparacion());
                productoBD.setCantTotal(suma);
                productoBD.setCategoria(producto.getCategoria());
                productoRespository.save(productoBD);
            });
        } else {
            productoRespository.save(producto);
        }
    }
    @Transactional
    public void eliminar(Long id) {
        // Aquí podrías verificar el rol si pasas el usuario como parámetro
        if (!productoRespository.existsById(id)) {
            throw new RuntimeException("No se encontró el Producto con el ID: " + id);
        }
        productoRespository.deleteById(id);
    }



    public Producto buscarPorId(Long id) {
        return productoRespository.findById(id).orElse(null);
    }



}
