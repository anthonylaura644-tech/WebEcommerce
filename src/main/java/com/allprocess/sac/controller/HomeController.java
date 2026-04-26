package com.allprocess.sac.controller;

import com.allprocess.sac.model.Usuario;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class HomeController {

    @GetMapping({"/", "/inicio"})
    public String raiz(HttpSession session) {
        Object u = session.getAttribute("usuario");
        if (u instanceof Usuario usuario) {
            return "redirect:" + AuthController.homePorRol(usuario.getRol());
        }
        return "redirect:/login";
    }
}
