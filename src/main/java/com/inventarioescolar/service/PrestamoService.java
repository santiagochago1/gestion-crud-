package com.inventarioescolar.service;

import com.inventarioescolar.model.Prestamo;
import com.inventarioescolar.model.Producto;
import com.inventarioescolar.repository.PrestamoRepository;
import com.inventarioescolar.repository.ProductoRespository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import jakarta.transaction.Transactional;
import java.time.LocalDate;

@Service
public class PrestamoService {

    @Autowired
    private PrestamoRepository prestamoRepository;

    @Autowired
    private ProductoRespository productoRepository;

    // @Transactional asegura que si algo falla, la base de datos no sufra cambios a medias
    @Transactional
    public void registrarPrestamo(Prestamo prestamo) {
        // 1. Obtener el producto completo desde la base de datos para tener el stock real
        Producto producto = productoRepository.findById(prestamo.getProducto().getId())
                .orElseThrow(() -> new RuntimeException("Producto no encontrado"));

        int cantidadAPrestar = prestamo.getCantidadPrestada();

        // 2. Tu validación (¡Excelente!)
        if (cantidadAPrestar <= 0) {
            throw new IllegalArgumentException("La cantidad a prestar debe ser mayor a cero.");
        }

        if (cantidadAPrestar > producto.getCantDisponible()) {
            throw new IllegalArgumentException("No hay suficiente stock disponible. Unidades en bodega: " + producto.getCantDisponible());
        }

        // 3. LA OPERACIÓN MATEMÁTICA: Mover los flujos de stock
        // Restamos de disponible y sumamos a ocupado
        producto.setCantDisponible(producto.getCantDisponible() - cantidadAPrestar);
        producto.setCantOcupada(producto.getCantOcupada() + cantidadAPrestar);

        // 4. Configurar datos automáticos del préstamo antes de guardar
        prestamo.setFechaPrestamo(LocalDate.now()); // Fecha de hoy
        prestamo.setEstado("ACTIVO"); // El profesor se lo lleva, queda activo

        productoRepository.save(producto); // Actualiza los stocks del producto
        prestamoRepository.save(prestamo);   // Guarda el ticket del préstamo
    }

    @Transactional
    public void devolverPrestamo(Long prestamoId) {
        // 1. Buscamos el préstamo en la base de datos por su ID
        Prestamo prestamo = prestamoRepository.findById(prestamoId)
                .orElseThrow(() -> new RuntimeException("El registro de préstamo no existe."));

        // Seguridad: Validamos que el préstamo no haya sido devuelto ya
        if ("DEVUELTO".equals(prestamo.getEstado())) {
            throw new IllegalStateException("Este préstamo ya fue devuelto anteriormente.");
        }

        // 2. Obtenemos el producto asociado a este préstamo
        Producto producto = prestamo.getProducto();
        int cantidadADevolver = prestamo.getCantidadPrestada();

        // 3. LA MATEMÁTICA INVERSA: Regresar el stock a su lugar
        // Restamos de ocupado y sumamos a disponible
        producto.setCantOcupada(producto.getCantOcupada() - cantidadADevolver);
        producto.setCantDisponible(producto.getCantDisponible() + cantidadADevolver);

        // 4. Actualizamos el estado del ticket del préstamo
        prestamo.setEstado("DEVUELTO");
        prestamo.setFechaDevolucion(LocalDate.now()); // Registra la fecha de hoy

        // 5. Guardamos los cambios de ambas entidades en la base de datos
        productoRepository.save(producto);
        prestamoRepository.save(prestamo);
    }
}
