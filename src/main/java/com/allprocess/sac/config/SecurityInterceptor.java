package com.allprocess.sac.config;

import com.allprocess.sac.controller.AuthController;
import com.allprocess.sac.model.RolUsuario;
import com.allprocess.sac.model.Usuario;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

@Component
public class SecurityInterceptor implements HandlerInterceptor {

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        String path = request.getRequestURI();

        if (path.equals("/login") || path.equals("/logout") || path.equals("/")
                || path.startsWith("/css/") || path.startsWith("/img/")
                || path.startsWith("/js/") || path.startsWith("/h2-console")
                || path.startsWith("/error") || path.startsWith("/webjars/")
                || path.equals("/favicon.ico")) {
            return true;
        }

        HttpSession session = request.getSession(false);
        Usuario usuario = (session != null) ? (Usuario) session.getAttribute("usuario") : null;

        if (usuario == null) {
            response.sendRedirect("/login");
            return false;
        }

        RolUsuario rol = usuario.getRol();

        if (path.startsWith("/admin/") && rol != RolUsuario.ADMIN) {
            response.sendRedirect(AuthController.homePorRol(rol));
            return false;
        }
        if (path.startsWith("/trabajador/") && rol != RolUsuario.TRABAJADOR) {
            response.sendRedirect(AuthController.homePorRol(rol));
            return false;
        }
        if (path.startsWith("/cliente/") && rol != RolUsuario.CLIENTE) {
            response.sendRedirect(AuthController.homePorRol(rol));
            return false;
        }

        return true;
    }
}
