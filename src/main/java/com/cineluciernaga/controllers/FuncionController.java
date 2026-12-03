package com.cineluciernaga.controllers;

import com.cineluciernaga.domain.Funcion;
import com.cineluciernaga.service.FuncionService;
import com.cineluciernaga.service.PeliculaService;
import com.cineluciernaga.service.ReglaNegocioException;
import com.cineluciernaga.service.ReservaService;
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
@RequestMapping("/admin/funciones")
public class FuncionController {

    private final FuncionService funcionService;
    private final PeliculaService peliculaService;
    private final ReservaService reservaService;
    private final MessageSource messageSource;

    //Inyección por constructor
    public FuncionController(FuncionService funcionService, PeliculaService peliculaService,
            ReservaService reservaService, MessageSource messageSource) {
        this.funcionService = funcionService;
        this.peliculaService = peliculaService;
        this.reservaService = reservaService;
        this.messageSource = messageSource;
    }

    @GetMapping("/listado")
    public String listado(Model model) {
        List<Funcion> funciones = funcionService.listar();
        model.addAttribute("funciones", funciones);
        model.addAttribute("totalFunciones", funciones.size());
        model.addAttribute("peliculas", peliculaService.listarActivas());
        model.addAttribute("funcion", new Funcion());
        return "funcion/listado";
    }

    @GetMapping("/consultar/{id}")
    public String consultar(@PathVariable("id") Long id, Model model, RedirectAttributes redirectAttributes) {
        Optional<Funcion> funcionOpt = funcionService.consultar(id);
        if (funcionOpt.isEmpty()) {
            redirectAttributes.addFlashAttribute("error", texto("funcion.error.noExiste"));
            return "redirect:/admin/funciones/listado";
        }
        model.addAttribute("funcion", funcionOpt.get());
        model.addAttribute("reservas", reservaService.listarPorFuncion(id));
        return "funcion/detalle";
    }

    @GetMapping("/modificar/{id}")
    public String modificar(@PathVariable("id") Long id, Model model, RedirectAttributes redirectAttributes) {
        Optional<Funcion> funcionOpt = funcionService.consultar(id);
        if (funcionOpt.isEmpty()) {
            redirectAttributes.addFlashAttribute("error", texto("funcion.error.noExiste"));
            return "redirect:/admin/funciones/listado";
        }
        model.addAttribute("funcion", funcionOpt.get());
        model.addAttribute("peliculas", peliculaService.listar());
        return "funcion/modifica";
    }

    //Sirve para crear (sin id, desde el modal) y para editar (con id, desde modifica.html)
    @PostMapping("/guardar")
    public String guardar(@Valid Funcion funcion, BindingResult bindingResult, Model model,
            RedirectAttributes redirectAttributes) {
        boolean esNueva = funcion.getId() == null;
        if (bindingResult.hasErrors()) {
            if (esNueva) {
                redirectAttributes.addFlashAttribute("error", erroresDe(bindingResult));
                return "redirect:/admin/funciones/listado";
            }
            model.addAttribute("peliculas", peliculaService.listar());
            return "funcion/modifica";
        }
        try {
            funcionService.guardar(funcion);
        } catch (ReglaNegocioException e) {
            if (esNueva) {
                redirectAttributes.addFlashAttribute("error", texto(e));
                return "redirect:/admin/funciones/listado";
            }
            model.addAttribute("error", texto(e));
            model.addAttribute("peliculas", peliculaService.listar());
            return "funcion/modifica";
        }
        redirectAttributes.addFlashAttribute("todoOk", texto("mensaje.guardado"));
        return "redirect:/admin/funciones/listado";
    }

    @PostMapping("/desactivar")
    public String desactivar(@RequestParam("id") Long id, RedirectAttributes redirectAttributes) {
        try {
            funcionService.desactivar(id);
            redirectAttributes.addFlashAttribute("todoOk", texto("funcion.desactivada"));
        } catch (ReglaNegocioException e) {
            redirectAttributes.addFlashAttribute("error", texto(e));
        }
        return "redirect:/admin/funciones/listado";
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
