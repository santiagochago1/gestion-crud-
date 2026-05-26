package com.inventarioescolar.service;

import com.inventarioescolar.model.Usuario;
import com.inventarioescolar.repository.UsuarioRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class UsuarioService {

    @Autowired
    private UsuarioRepository usuarioRepository;

    public void agregar(Usuario usuario) {
        usuario.setRol("USER");
        usuarioRepository.save(usuario);
    }

    public Usuario login(String nombreUsuario, String contrasenia){
        Usuario usuarioEncontrado = usuarioRepository.findByUsuario(nombreUsuario);

        if(usuarioEncontrado != null && usuarioEncontrado.getContrasenia().equals(contrasenia)){
            return usuarioEncontrado;
        }

        return null;
    }

}
