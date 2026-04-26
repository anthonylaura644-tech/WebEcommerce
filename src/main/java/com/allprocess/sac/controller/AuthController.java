package com.allprocess.sac.controller;

import com.allprocess.sac.model.Usuario;
import com.allprocess.sac.repository.UsuarioRepository;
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

    public AuthController(UsuarioRepository usuarioRepository) {
        this.usuarioRepository = usuarioRepository;
    }

    @GetMapping("/login")
    public String login(Model model) {
        model.addAttribute("seccionActiva", "login");
        return "login";
    }

    @PostMapping("/login")
    public String hacerLogin(@RequestParam String username,
                             @RequestParam String password,
                             HttpSession session,
                             Model model) {
        Optional<Usuario> u = usuarioRepository.findByUsername(username);
        if (u.isPresent() && u.get().getPassword().equals(password)) {
            session.setAttribute("usuario", u.get());
            return "redirect:/inicio";
        }
        model.addAttribute("error", "Usuario o contrasena incorrectos");
        model.addAttribute("seccionActiva", "login");
        return "login";
    }

    @GetMapping("/logout")
    public String logout(HttpSession session) {
        session.invalidate();
        return "redirect:/login";
    }
}
