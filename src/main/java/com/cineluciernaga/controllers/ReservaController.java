package com.cineluciernaga.controllers;

import com.cineluciernaga.domain.EstadoReserva;
import com.cineluciernaga.domain.Reserva;
import com.cineluciernaga.domain.SolicitudReserva;
import com.cineluciernaga.service.ReglaNegocioException;
import com.cineluciernaga.service.ReservaService;
import jakarta.validation.Valid;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Locale;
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
@RequestMapping("/reservas")
public class ReservaController {

    private final ReservaService reservaService;
    private final MessageSource messageSource;

    //Inyección por constructor
    public ReservaController(ReservaService reservaService, MessageSource messageSource) {
        this.reservaService = reservaService;
        this.messageSource = messageSource;
    }

    @PostMapping("/reservar")
    public String reservar(@Valid SolicitudReserva solicitud, BindingResult bindingResult,
            RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            FieldError primerError = bindingResult.getFieldError();
            redirectAttributes.addFlashAttribute("error", primerError != null
                    ? primerError.getDefaultMessage()
                    : texto("reserva.error.cantidad"));
            return "redirect:/cartelera";
        }
        try {
            Reserva reserva = reservaService.reservar(solicitud.getFuncionId(), solicitud.getCantidad(), emailAutenticado());
            redirectAttributes.addFlashAttribute("todoOk", texto("reserva.ok"));
            return "redirect:/reservas/confirmacion/" + reserva.getId();
        } catch (ReglaNegocioException e) {
            redirectAttributes.addFlashAttribute("error", texto(e));
            return "redirect:/cartelera";
        }
    }

    @GetMapping("/listado")
    public String listado(Model model) {
        List<Reserva> reservas = reservaService.listarPropias(emailAutenticado());
        int entradasConfirmadas = reservas.stream()
                .filter(r -> r.getEstado() == EstadoReserva.CONFIRMADA)
                .mapToInt(Reserva::getCantidad)
                .sum();
        model.addAttribute("reservas", reservas);
        model.addAttribute("entradasConfirmadas", entradasConfirmadas);
        //La vista lo usa para saber qué reservas todavía se pueden cancelar
        model.addAttribute("ahora", LocalDateTime.now());
        return "reserva/listado";
    }

    //Pantalla de confirmación; una reserva ajena termina en la página de acceso denegado
    @GetMapping("/confirmacion/{id}")
    public String confirmacion(@PathVariable("id") Long id, Model model, RedirectAttributes redirectAttributes) {
        try {
            model.addAttribute("reserva", reservaService.consultarPropia(id, emailAutenticado()));
        } catch (ReglaNegocioException e) {
            redirectAttributes.addFlashAttribute("error", texto(e));
            return "redirect:/reservas/listado";
        }
        model.addAttribute("ahora", LocalDateTime.now());
        return "reserva/confirmacion";
    }

    @PostMapping("/cancelar")
    public String cancelar(@RequestParam("id") Long id, RedirectAttributes redirectAttributes) {
        try {
            reservaService.cancelar(id, emailAutenticado());
            redirectAttributes.addFlashAttribute("todoOk", texto("reserva.cancelada"));
        } catch (ReglaNegocioException e) {
            redirectAttributes.addFlashAttribute("error", texto(e));
        }
        return "redirect:/reservas/listado";
    }

    //Correo de la sesión actual (patrón de la semana 12)
    private String emailAutenticado() {
        return SecurityContextHolder.getContext().getAuthentication().getName();
    }

    private String texto(String clave) {
        return messageSource.getMessage(clave, null, Locale.getDefault());
    }

    private String texto(ReglaNegocioException e) {
        return messageSource.getMessage(e.getClaveMensaje(), e.getArgumentos(), Locale.getDefault());
    }
}
