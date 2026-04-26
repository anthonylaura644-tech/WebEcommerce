package com.allprocess.sac.config;

import com.allprocess.sac.model.Usuario;
import com.allprocess.sac.service.CarritoService;
import jakarta.servlet.http.HttpSession;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.method.support.ModelAndViewContainer;
import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.web.servlet.ModelAndView;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@Configuration
public class WebMvcConfig implements WebMvcConfigurer {

    private final SecurityInterceptor securityInterceptor;
    private final CarritoService carritoService;

    public WebMvcConfig(SecurityInterceptor securityInterceptor, CarritoService carritoService) {
        this.securityInterceptor = securityInterceptor;
        this.carritoService = carritoService;
    }

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(securityInterceptor);
        registry.addInterceptor(new HandlerInterceptor() {
            @Override
            public void postHandle(HttpServletRequest request, HttpServletResponse response,
                                   Object handler, ModelAndView modelAndView) {
                if (modelAndView == null) return;
                String viewName = modelAndView.getViewName();
                if (viewName != null && viewName.startsWith("redirect:")) return;
                HttpSession s = request.getSession(false);
                if (s != null) {
                    Object u = s.getAttribute("usuario");
                    if (u instanceof Usuario usuario) {
                        modelAndView.addObject("usuarioActual", usuario);
                        modelAndView.addObject("rolActual", usuario.getRol().name());
                    }
                }
                modelAndView.addObject("carritoCount", carritoService.getTotalItems());
            }
        });
    }
}
