
package com.matias.user_service.controller;

import java.util.Map;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/admin")
public class AdminController {

    @GetMapping("/dashboard")
    public Map<String, String> dashboard() {

        return Map.of(
            "message", "Bienvenido al panel de administracion",
            "status", "OK"
        );
    }
}
