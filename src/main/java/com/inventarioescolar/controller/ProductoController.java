package com.inventarioescolar.controller;

import com.inventarioescolar.model.Prestamo;
import com.inventarioescolar.model.Producto;
import com.inventarioescolar.model.Usuario;
import com.inventarioescolar.repository.CategoriaRepository;
import com.inventarioescolar.repository.ProductoRespository;
import com.inventarioescolar.repository.UsuarioRepository;
import com.inventarioescolar.service.ExcelService;
import com.inventarioescolar.service.PrestamoService;
import com.inventarioescolar.service.ProductoService;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.InputStreamResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.util.List;

@Controller
public class ProductoController {

    @Autowired
    private ExcelService excelService;

    @Autowired
    private ProductoService productoService;

    @Autowired
    private CategoriaRepository categoriaRepository;

    @Autowired
    private ProductoRespository productoRespository;

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private PrestamoService prestamoService;

    @GetMapping("/home")
    public String mostrarHome(HttpSession session, Model model) {
        // 1. Verificamos quién entró
        Usuario usuarioLogueado = (Usuario) session.getAttribute("usuarioSesion");

        // 2. Seguridad: Si nadie ha iniciado sesión, mándalo al login
        if (usuarioLogueado == null) {
            return "redirect:/login";
        }

        // 3. Si llegó aquí, es porque hay sesión. Cargamos los productos.
        List<Producto> lista = productoService.listar(); // O tu repository directamente
        model.addAttribute("productos", lista);
        model.addAttribute("usuarioLogueado", usuarioLogueado);

        // 4. Retornamos la vista que ya creamos antes
        return "lista-productos";
    }

    @GetMapping("/productos/editar/{id}")
    public String mostrarFormularioEditar(@PathVariable("id") Long id, HttpSession session, Model model) {
        Usuario usuario = (Usuario) session.getAttribute("usuarioSesion");
        if (usuario == null || !usuario.getRol().equals("ADMIN")) {
            return "redirect:/home";
        }

        Producto producto = productoService.buscarPorId(id);
        model.addAttribute("producto", producto);
        // ENVIAMOS LAS CATEGORÍAS AL HTML TAMBIÉN AQUÍ
        model.addAttribute("categorias", categoriaRepository.findAll());
        return "editar-producto";
    }

    @PostMapping("/productos/actualizar")
    public String actualizarProducto(@ModelAttribute("producto") Producto producto, HttpSession session, Model model) {
        Usuario usuario = (Usuario) session.getAttribute("usuarioSesion");
        if (usuario == null || !usuario.getRol().equals("ADMIN")) {
            return "redirect:/home";
        }

        try {
            productoService.guardar(producto);
        } catch (RuntimeException e) {
            // Si falla la validación, recargamos el formulario enviando el error
            model.addAttribute("categorias", categoriaRepository.findAll());
            model.addAttribute("error", e.getMessage());
            return "editar-producto"; // Te regresa al HTML de editar con el aviso
        }
        return "redirect:/home";
    }

    // 1. Mostrar el formulario de registro
    @GetMapping("/productos/nuevo")
    public String mostrarFormularioNuevo(HttpSession session, Model model) {
        Usuario usuario = (Usuario) session.getAttribute("usuarioSesion");
        if (usuario == null || !usuario.getRol().equals("ADMIN")) {
            return "redirect:/home";
        }

        model.addAttribute("producto", new Producto());
        // ENVIAMOS LAS CATEGORÍAS AL HTML
        model.addAttribute("categorias", categoriaRepository.findAll());
        return "formulario-producto";
    }

    // 2. Procesar el guardado
    @PostMapping("/productos/guardar")
    public String guardarProducto(@ModelAttribute("producto") Producto producto, Model model, HttpSession session) {
        Usuario usuario = (Usuario) session.getAttribute("usuarioSesion");
        if (usuario == null || !usuario.getRol().equals("ADMIN")) {
            return "redirect:/home";
        }

        try {
            productoService.guardar(producto);
        } catch (RuntimeException e) {
            model.addAttribute("categorias", categoriaRepository.findAll());
            model.addAttribute("error", e.getMessage());
            return "formulario-producto"; // Te regresa al HTML de creación con el aviso
        }
        return "redirect:/home";
    }

    @GetMapping("/productos/eliminar/{id}")
    public String eliminarProducto(@PathVariable("id") Long id, HttpSession session) {
        Usuario usuario = (Usuario) session.getAttribute("usuarioSesion");

        // Seguridad estricta: Si no es ADMIN, lo pateamos al home
        if (usuario == null || !usuario.getRol().equals("ADMIN")) {
            return "redirect:/home";
        }

        // Si es admin, procedemos a borrar
        productoService.eliminar(id);
        return "redirect:/home";
    }

    @GetMapping("/prestamos/nuevo")
    public String mostrarFormularioPrestamo(HttpSession session, Model model) {
        Usuario admin = (Usuario) session.getAttribute("usuarioSesion");
        if (admin == null || !admin.getRol().equals("ADMIN")) return "redirect:/home";

        model.addAttribute("prestamo", new Prestamo());
        model.addAttribute("usuarios", usuarioRepository.findAll()); // Lista de profesores
        model.addAttribute("productos", productoRespository.findAll()); // Lista de equipos
        return "formulario-prestamo";
    }

    @PostMapping("/prestamos/guardar")
    public String guardarPrestamo(@ModelAttribute Prestamo prestamo, HttpSession session) {
        try {
            prestamoService.registrarPrestamo(prestamo);
            return "redirect:/prestamos";
        } catch (Exception e) {
            return "redirect:/prestamos/nuevo?error=" + e.getMessage();
        }
    }

    @GetMapping("/productos/exportar/excel")
    public ResponseEntity<Resource> descargarInventarioExcel(HttpSession session) {
        // Protección de seguridad: solo usuarios logueados pueden descargar
        Usuario usuarioLogueado = (Usuario) session.getAttribute("usuarioSesion");
        if (usuarioLogueado == null) {
            return ResponseEntity.status(403).build();
        }

        try {
            ByteArrayInputStream stream = excelService.exportarInventarioAExcel();
            InputStreamResource file = new InputStreamResource(stream);

            // Configuramos las cabeceras HTTP para indicarle al navegador que es un archivo descargable
            return ResponseEntity.ok()
                    .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=inventario_colegio.xlsx")
                    .contentType(MediaType.parseMediaType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"))
                    .body(file);

        } catch (IOException e) {
            return ResponseEntity.internalServerError().build();
        }
    }

}
