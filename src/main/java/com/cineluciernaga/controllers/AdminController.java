package com.cineluciernaga.controllers;

import com.cineluciernaga.service.FuncionService;
import com.cineluciernaga.service.PeliculaService;
import com.cineluciernaga.service.ReservaService;
import com.cineluciernaga.service.UsuarioService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class AdminController {

    private final PeliculaService peliculaService;
    private final FuncionService funcionService;
    private final UsuarioService usuarioService;
    private final ReservaService reservaService;

    //Inyección por constructor
    public AdminController(PeliculaService peliculaService, FuncionService funcionService,
            UsuarioService usuarioService, ReservaService reservaService) {
        this.peliculaService = peliculaService;
        this.funcionService = funcionService;
        this.usuarioService = usuarioService;
        this.reservaService = reservaService;
    }

    //Panel de administración: destino del ADMIN al iniciar sesión
    @GetMapping("/admin")
    public String panel(Model model) {
        model.addAttribute("peliculasActivas", peliculaService.contarActivas());
        model.addAttribute("funcionesProximas", funcionService.contarProximas());
        model.addAttribute("usuariosActivos", usuarioService.contarActivos());
        model.addAttribute("reservasConfirmadas", reservaService.contarConfirmadas());
        return "admin/panel";
    }
}
