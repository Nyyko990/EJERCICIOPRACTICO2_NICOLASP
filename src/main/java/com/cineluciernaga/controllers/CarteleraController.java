package com.cineluciernaga.controllers;

import com.cineluciernaga.service.CarteleraService;
import com.cineluciernaga.service.ReglaNegocioException;
import java.time.LocalDate;
import java.util.List;
import java.util.Locale;
import org.springframework.context.MessageSource;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class CarteleraController {

    private final CarteleraService carteleraService;
    private final MessageSource messageSource;

    //Inyección por constructor
    public CarteleraController(CarteleraService carteleraService, MessageSource messageSource) {
        this.carteleraService = carteleraService;
        this.messageSource = messageSource;
    }

    //Los filtros viajan por GET para que la búsqueda se pueda recargar o compartir
    @GetMapping("/cartelera")
    public String cartelera(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate desde,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate hasta,
            @RequestParam(required = false) String genero,
            @RequestParam(required = false) String titulo,
            Model model) {
        try {
            model.addAttribute("funciones", carteleraService.buscar(desde, hasta, genero, titulo));
        } catch (ReglaNegocioException e) {
            model.addAttribute("funciones", List.of());
            model.addAttribute("error", messageSource.getMessage(e.getClaveMensaje(), e.getArgumentos(), Locale.getDefault()));
        }
        model.addAttribute("generos", carteleraService.listarGeneros());
        model.addAttribute("desde", desde);
        model.addAttribute("hasta", hasta);
        model.addAttribute("genero", genero);
        model.addAttribute("titulo", titulo);
        return "cartelera/listado";
    }
}
