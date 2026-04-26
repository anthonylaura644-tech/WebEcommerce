package com.allprocess.sac.controller;

import com.allprocess.sac.model.RolUsuario;
import com.allprocess.sac.model.Usuario;
import com.allprocess.sac.repository.UsuarioRepository;
import com.allprocess.sac.service.CarritoService;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.Optional;

@Controller
public class AuthController {

    private final UsuarioRepository usuarioRepository;
    private final CarritoService carritoService;

    public AuthController(UsuarioRepository usuarioRepository, CarritoService carritoService) {
        this.usuarioRepository = usuarioRepository;
        this.carritoService = carritoService;
    }

    public static String homePorRol(RolUsuario rol) {
        if (rol == null) return "/login";
        return switch (rol) {
            case ADMIN -> "/admin/dashboard";
            case TRABAJADOR -> "/trabajador/dashboard";
            case CLIENTE -> "/cliente/inicio";
        };
    }

    @GetMapping("/login")
    public String login(HttpSession session, Model model) {
        Object u = session.getAttribute("usuario");
        if (u instanceof Usuario usuario) {
            return "redirect:" + homePorRol(usuario.getRol());
        }
        model.addAttribute("seccionActiva", "login");
        return "login";
    }

    @PostMapping("/login")
    public String hacerLogin(@RequestParam String username,
                             @RequestParam String password,
                             HttpSession session,
                             Model model) {
        Optional<Usuario> u = usuarioRepository.findByUsername(username.trim());
        if (u.isPresent() && u.get().getPassword().equals(password)) {
            session.setAttribute("usuario", u.get());
            carritoService.vaciar();
            return "redirect:" + homePorRol(u.get().getRol());
        }
        model.addAttribute("error", "Usuario o contraseña incorrectos");
        model.addAttribute("seccionActiva", "login");
        return "login";
    }

    @GetMapping("/logout")
    public String logout(HttpSession session) {
        carritoService.vaciar();
        session.invalidate();
        return "redirect:/login";
    }
}
