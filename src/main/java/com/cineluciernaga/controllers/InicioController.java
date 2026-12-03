package com.cineluciernaga.controllers;

import com.cineluciernaga.service.CarteleraService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class InicioController {

    private static final int FUNCIONES_EN_PORTADA = 4;

    private final CarteleraService carteleraService;

    //Inyección por constructor
    public InicioController(CarteleraService carteleraService) {
        this.carteleraService = carteleraService;
    }

    @GetMapping({"/", "/inicio"})
    public String inicio(Model model) {
        model.addAttribute("proximasFunciones", carteleraService.proximas(FUNCIONES_EN_PORTADA));
        return "index";
    }
}
