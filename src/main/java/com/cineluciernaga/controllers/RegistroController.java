package com.cineluciernaga.controllers;

import com.cineluciernaga.domain.Usuario;
import com.cineluciernaga.service.ReglaNegocioException;
import com.cineluciernaga.service.UsuarioService;
import jakarta.validation.Valid;
import java.util.Locale;
import org.springframework.context.MessageSource;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/registro")
public class RegistroController {

    private final UsuarioService usuarioService;
    private final MessageSource messageSource;

    //Inyección por constructor
    public RegistroController(UsuarioService usuarioService, MessageSource messageSource) {
        this.usuarioService = usuarioService;
        this.messageSource = messageSource;
    }

    @GetMapping("/nuevo")
    public String nuevo(Model model) {
        model.addAttribute("usuario", new Usuario());
        return "registro/nuevo";
    }

    @PostMapping("/crear")
    public String crear(@Valid Usuario usuario, BindingResult bindingResult, Model model,
            RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            return "registro/nuevo";
        }
        try {
            usuarioService.registrar(usuario);
        } catch (ReglaNegocioException e) {
            //Se vuelve al formulario con lo que la persona escribió, sin la clave
            usuario.setPassword(null);
            model.addAttribute("error", messageSource.getMessage(e.getClaveMensaje(), e.getArgumentos(), Locale.getDefault()));
            return "registro/nuevo";
        }
        redirectAttributes.addFlashAttribute("todoOk", messageSource.getMessage("registro.ok", null, Locale.getDefault()));
        return "redirect:/login";
    }
}
