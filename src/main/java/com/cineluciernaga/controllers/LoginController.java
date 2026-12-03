package com.cineluciernaga.controllers;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
public class LoginController {

    //Muestra el formulario; el POST /login lo procesa Spring Security.
    //Es un controlador (no un view controller) para que lleguen los mensajes flash, como el del registro
    @GetMapping("/login")
    public String login() {
        return "login";
    }

    //Spring Security reenvía aquí cualquier acceso denegado, incluso de un POST,
    //por eso acepta todos los métodos HTTP
    @RequestMapping("/acceso_denegado")
    public String accesoDenegado() {
        return "acceso_denegado";
    }
}
