package com.cineluciernaga.controllers;

import com.cineluciernaga.domain.Pelicula;
import com.cineluciernaga.service.FuncionService;
import com.cineluciernaga.service.PeliculaService;
import com.cineluciernaga.service.ReglaNegocioException;
import jakarta.validation.Valid;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.stream.Collectors;
import org.springframework.context.MessageSource;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin/peliculas")
public class PeliculaController {

    private final PeliculaService peliculaService;
    private final FuncionService funcionService;
    private final MessageSource messageSource;

    //Inyección por constructor
    public PeliculaController(PeliculaService peliculaService, FuncionService funcionService,
            MessageSource messageSource) {
        this.peliculaService = peliculaService;
        this.funcionService = funcionService;
        this.messageSource = messageSource;
    }

    @GetMapping("/listado")
    public String listado(Model model) {
        List<Pelicula> peliculas = peliculaService.listar();
        model.addAttribute("peliculas", peliculas);
        model.addAttribute("totalPeliculas", peliculas.size());
        model.addAttribute("pelicula", new Pelicula());
        return "pelicula/listado";
    }

    @GetMapping("/consultar/{id}")
    public String consultar(@PathVariable("id") Long id, Model model, RedirectAttributes redirectAttributes) {
        Optional<Pelicula> peliculaOpt = peliculaService.consultar(id);
        if (peliculaOpt.isEmpty()) {
            redirectAttributes.addFlashAttribute("error", texto("pelicula.error.noExiste"));
            return "redirect:/admin/peliculas/listado";
        }
        model.addAttribute("pelicula", peliculaOpt.get());
        model.addAttribute("funciones", funcionService.listarPorPelicula(id));
        return "pelicula/detalle";
    }

    @GetMapping("/modificar/{id}")
    public String modificar(@PathVariable("id") Long id, Model model, RedirectAttributes redirectAttributes) {
        Optional<Pelicula> peliculaOpt = peliculaService.consultar(id);
        if (peliculaOpt.isEmpty()) {
            redirectAttributes.addFlashAttribute("error", texto("pelicula.error.noExiste"));
            return "redirect:/admin/peliculas/listado";
        }
        model.addAttribute("pelicula", peliculaOpt.get());
        return "pelicula/modifica";
    }

    //Sirve para crear (sin id, desde el modal) y para editar (con id, desde modifica.html)
    @PostMapping("/guardar")
    public String guardar(@Valid Pelicula pelicula, BindingResult bindingResult, Model model,
            RedirectAttributes redirectAttributes) {
        boolean esNueva = pelicula.getId() == null;
        if (bindingResult.hasErrors()) {
            if (esNueva) {
                redirectAttributes.addFlashAttribute("error", erroresDe(bindingResult));
                return "redirect:/admin/peliculas/listado";
            }
            return "pelicula/modifica";
        }
        try {
            peliculaService.guardar(pelicula);
        } catch (ReglaNegocioException e) {
            if (esNueva) {
                redirectAttributes.addFlashAttribute("error", texto(e));
                return "redirect:/admin/peliculas/listado";
            }
            model.addAttribute("error", texto(e));
            return "pelicula/modifica";
        }
        redirectAttributes.addFlashAttribute("todoOk", texto("mensaje.guardado"));
        return "redirect:/admin/peliculas/listado";
    }

    @PostMapping("/desactivar")
    public String desactivar(@RequestParam("id") Long id, RedirectAttributes redirectAttributes) {
        try {
            peliculaService.desactivar(id);
            redirectAttributes.addFlashAttribute("todoOk", texto("pelicula.desactivada"));
        } catch (ReglaNegocioException e) {
            redirectAttributes.addFlashAttribute("error", texto(e));
        }
        return "redirect:/admin/peliculas/listado";
    }

    private String erroresDe(BindingResult bindingResult) {
        return bindingResult.getFieldErrors().stream()
                .map(FieldError::getDefaultMessage)
                .distinct()
                .collect(Collectors.joining(" "));
    }

    private String texto(String clave) {
        return messageSource.getMessage(clave, null, Locale.getDefault());
    }

    private String texto(ReglaNegocioException e) {
        return messageSource.getMessage(e.getClaveMensaje(), e.getArgumentos(), Locale.getDefault());
    }
}
