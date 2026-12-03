package com.cineluciernaga.controllers;

import com.cineluciernaga.domain.Contacto;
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
@RequestMapping("/contacto")
public class ContactoController {

    private final MessageSource messageSource;

    //Inyección por constructor
    public ContactoController(MessageSource messageSource) {
        this.messageSource = messageSource;
    }

    @GetMapping
    public String formulario(Model model) {
        if (!model.containsAttribute("contacto")) {
            model.addAttribute("contacto", new Contacto());
        }
        return "contacto/formulario";
    }

    //El mensaje no se guarda ni se envía por correo: se valida y se confirma en pantalla
    @PostMapping
    public String enviar(@Valid Contacto contacto, BindingResult bindingResult, RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            return "contacto/formulario";
        }
        redirectAttributes.addFlashAttribute("contactoEnviado", contacto);
        redirectAttributes.addFlashAttribute("todoOk", messageSource.getMessage("contacto.ok", null, Locale.getDefault()));
        return "redirect:/contacto";
    }
}
