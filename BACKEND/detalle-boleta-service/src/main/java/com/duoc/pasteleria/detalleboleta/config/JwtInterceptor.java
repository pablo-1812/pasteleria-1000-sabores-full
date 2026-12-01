package com.duoc.pasteleria.detalleboleta.config;

import com.duoc.pasteleria.detalleboleta.exception.ForbiddenException;
import com.duoc.pasteleria.detalleboleta.exception.UnauthorizedException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.util.Arrays;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.stereotype.Component;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerInterceptor;

@Component
@RequiredArgsConstructor
public class JwtInterceptor implements HandlerInterceptor {

    private static final String PREFIJO = "Bearer ";

    private final JwtService jwtService;

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        if (!(handler instanceof HandlerMethod)) {
            return true;
        }
        String cabecera = request.getHeader(HttpHeaders.AUTHORIZATION);
        if (cabecera == null || !cabecera.startsWith(PREFIJO)) {
            throw new UnauthorizedException("Token ausente, inválido o vencido");
        }
        SesionUsuario sesion = jwtService.validarAccessToken(cabecera.substring(PREFIJO.length()).trim());
        RolesPermitidos roles = ((HandlerMethod) handler).getMethodAnnotation(RolesPermitidos.class);
        if (roles != null && !Arrays.asList(roles.value()).contains(sesion.rol())) {
            throw new ForbiddenException("No tiene permisos para realizar esta operación");
        }
        request.setAttribute(SesionUsuario.ATRIBUTO, sesion);
        return true;
    }
}
