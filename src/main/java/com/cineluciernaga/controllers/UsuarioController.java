package com.cineluciernaga.controllers;

import com.cineluciernaga.domain.Usuario;
import com.cineluciernaga.service.ReglaNegocioException;
import com.cineluciernaga.service.ReservaService;
import com.cineluciernaga.service.UsuarioService;
import jakarta.validation.Valid;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.stream.Collectors;
import org.springframework.context.MessageSource;
import org.springframework.security.core.context.SecurityContextHolder;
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
@RequestMapping("/admin/usuarios")
public class UsuarioController {

    private final UsuarioService usuarioService;
    private final ReservaService reservaService;
    private final MessageSource messageSource;

    //Inyección por constructor
    public UsuarioController(UsuarioService usuarioService, ReservaService reservaService,
            MessageSource messageSource) {
        this.usuarioService = usuarioService;
        this.reservaService = reservaService;
        this.messageSource = messageSource;
    }

    @GetMapping("/listado")
    public String listado(Model model) {
        List<Usuario> usuarios = usuarioService.listar();
        model.addAttribute("usuarios", usuarios);
        model.addAttribute("totalUsuarios", usuarios.size());
        model.addAttribute("roles", usuarioService.listarRoles());
        model.addAttribute("usuario", new Usuario());
        model.addAttribute("emailSesion", emailAutenticado());
        return "usuario/listado";
    }

    @GetMapping("/consultar/{id}")
    public String consultar(@PathVariable("id") Long id, Model model, RedirectAttributes redirectAttributes) {
        Optional<Usuario> usuarioOpt = usuarioService.consultar(id);
        if (usuarioOpt.isEmpty()) {
            redirectAttributes.addFlashAttribute("error", texto("usuario.error.noExiste"));
            return "redirect:/admin/usuarios/listado";
        }
        model.addAttribute("usuario", usuarioOpt.get());
        model.addAttribute("reservas", reservaService.listarPorUsuario(id));
        return "usuario/detalle";
    }

    @GetMapping("/modificar/{id}")
    public String modificar(@PathVariable("id") Long id, Model model, RedirectAttributes redirectAttributes) {
        Optional<Usuario> usuarioOpt = usuarioService.consultar(id);
        if (usuarioOpt.isEmpty()) {
            redirectAttributes.addFlashAttribute("error", texto("usuario.error.noExiste"));
            return "redirect:/admin/usuarios/listado";
        }
        model.addAttribute("usuario", usuarioOpt.get());
        model.addAttribute("roles", usuarioService.listarRoles());
        return "usuario/modifica";
    }

    //Sirve para crear (sin id, desde el modal) y para editar (con id, desde modifica.html)
    @PostMapping("/guardar")
    public String guardar(@Valid Usuario usuario, BindingResult bindingResult, Model model,
            RedirectAttributes redirectAttributes) {
        boolean esNuevo = usuario.getId() == null;
        if (bindingResult.hasErrors()) {
            if (esNuevo) {
                redirectAttributes.addFlashAttribute("error", erroresDe(bindingResult));
                return "redirect:/admin/usuarios/listado";
            }
            model.addAttribute("roles", usuarioService.listarRoles());
            return "usuario/modifica";
        }
        try {
            usuarioService.guardar(usuario, emailAutenticado());
        } catch (ReglaNegocioException e) {
            if (esNuevo) {
                redirectAttributes.addFlashAttribute("error", texto(e));
                return "redirect:/admin/usuarios/listado";
            }
            model.addAttribute("error", texto(e));
            model.addAttribute("roles", usuarioService.listarRoles());
            return "usuario/modifica";
        }
        redirectAttributes.addFlashAttribute("todoOk", texto("mensaje.guardado"));
        return "redirect:/admin/usuarios/listado";
    }

    @PostMapping("/desactivar")
    public String desactivar(@RequestParam("id") Long id, RedirectAttributes redirectAttributes) {
        try {
            usuarioService.desactivar(id, emailAutenticado());
            redirectAttributes.addFlashAttribute("todoOk", texto("usuario.desactivado"));
        } catch (ReglaNegocioException e) {
            redirectAttributes.addFlashAttribute("error", texto(e));
        }
        return "redirect:/admin/usuarios/listado";
    }

    private String emailAutenticado() {
        return SecurityContextHolder.getContext().getAuthentication().getName();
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
