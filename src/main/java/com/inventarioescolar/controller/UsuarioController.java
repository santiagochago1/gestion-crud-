package com.inventarioescolar.controller;

import com.inventarioescolar.model.Usuario;
import com.inventarioescolar.repository.UsuarioRepository;
import com.inventarioescolar.service.UsuarioService;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;

@Controller
public class UsuarioController {

    @Autowired
    private UsuarioService usuarioService;

    @Autowired
    private UsuarioRepository usuarioRepository;

    @GetMapping("/registro")
    public String mostrarRegistro (Model model){
        model.addAttribute("usuarioAtributo", new Usuario());
        return "registro";
    }

    @PostMapping("/registro/guardar")
    public String GuardarUsuario(@ModelAttribute("UsuarioAtributo")Usuario usuario){
        usuarioService.agregar(usuario);
        return "redirect:/login?exito";
    }

    @GetMapping("/usuarios")
    public String listarUsuarios(HttpSession session, Model model) {
        Usuario usuarioLogueado = (Usuario) session.getAttribute("usuarioSesion");

        // Seguridad: Si no ha iniciado sesión o no es ADMIN, se le deniega el acceso
        if (usuarioLogueado == null || !usuarioLogueado.getRol().equals("ADMIN")) {
            return "redirect:/home";
        }

        // Pasamos el usuario logueado para mantener la coherencia de la interfaz
        model.addAttribute("usuarioLogueado", usuarioLogueado);
        // Pasamos la lista de todos los usuarios registrados
        model.addAttribute("usuarios", usuarioRepository.findAll());

        return "lista-usuarios"; // Nombre del nuevo archivo HTML
    }
}



