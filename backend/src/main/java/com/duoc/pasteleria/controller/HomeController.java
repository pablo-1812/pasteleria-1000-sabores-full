package com.duoc.pasteleria.controller;

import java.util.Map;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class HomeController {

    @GetMapping("/")
    public Map<String, String> inicio() {
        return Map.of(
                "app", "API Pastelería 1000 Sabores",
                "estado", "OK",
                "swagger", "http://localhost:8080/doc/swagger-ui.html");
    }
}
