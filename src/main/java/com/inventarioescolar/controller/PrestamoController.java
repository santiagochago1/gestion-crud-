package com.inventarioescolar.controller;

import com.inventarioescolar.model.Usuario;
import com.inventarioescolar.service.PrestamoService;
import com.inventarioescolar.repository.PrestamoRepository;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@Controller
public class PrestamoController {

    @Autowired
    private PrestamoService prestamoService;

    @Autowired
    private PrestamoRepository prestamoRepository;

    // 1. Ver la tabla con todos los préstamos
    @GetMapping("/prestamos")
    public String listarPrestamos(HttpSession session, Model model) {
        Usuario usuarioLogueado = (Usuario) session.getAttribute("usuarioSesion");

        if (usuarioLogueado == null) {
            return "redirect:/"; // Si no está logueado, al login
        }

        model.addAttribute("usuarioLogueado", usuarioLogueado);
        // Enviamos todos los préstamos a la vista
        model.addAttribute("prestamos", prestamoRepository.findAll());
        return "lista-prestamos";
    }

    // 2. Ruta para procesar la devolución de un equipo
    @GetMapping("/prestamos/devolver/{id}")
    public String devolverEquipo(@PathVariable("id") Long id, HttpSession session) {
        Usuario usuarioLogueado = (Usuario) session.getAttribute("usuarioSesion");

        // Seguridad: Solo el ADMIN puede registrar el retorno físico de los equipos
        if (usuarioLogueado == null || !usuarioLogueado.getRol().equals("ADMIN")) {
            return "redirect:/home";
        }

        try {
            prestamoService.devolverPrestamo(id);
        } catch (Exception e) {
            // Aquí podrías manejar errores (ej: si ya estaba devuelto), por ahora redirigimos
            return "redirect:/prestamos?error=" + e.getMessage();
        }

        return "redirect:/prestamos"; // Refresca la tabla y muestra los cambios
    }
}
