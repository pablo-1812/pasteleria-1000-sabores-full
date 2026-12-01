package com.duoc.pasteleria.detalleboleta.config;

public record SesionUsuario(Long uid, String email, String rol) {

    public static final String ATRIBUTO = "sesionUsuario";
}
