package com.inventarioescolar.controller;

import com.inventarioescolar.model.Usuario;
import com.inventarioescolar.service.UsuarioService;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;

@Controller
public class LoginRegistro {
    @Autowired
    UsuarioService usuarioService;

    @GetMapping("/login")
    public String mostrarLogin(Model model){
        model.addAttribute("usuarioFormulario", new Usuario() );
        return "login";
    }

    @PostMapping("/login")
    public String procesarLogin(@ModelAttribute("usuarioFormulario") Usuario usuarioFormulario,
                                HttpSession session,
                                Model model) {

        // Cambiamos el nombre de la variable a 'usuarioFormulario' para que no choque
        Usuario usuarioLogueado = usuarioService.login(
                usuarioFormulario.getUsuario(),
                usuarioFormulario.getContrasenia()
        );

        if (usuarioLogueado != null) {
            session.setAttribute("usuarioSesion", usuarioLogueado);
            return "redirect:/home";
        } else {
            model.addAttribute("error", "Usuario o contraseña incorrectos");
            return "login";
        }
    }

    @GetMapping("/logout")
    public String logout(HttpSession session){
        session.invalidate();
        return "redirect:/login";
    }
}
