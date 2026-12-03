package com.cineluciernaga.domain;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.io.Serializable;
import lombok.Data;

//Datos del formulario de contacto; no se guarda en la base de datos
@Data
public class Contacto implements Serializable {

    private static final long serialVersionUID = 1L;

    @NotBlank(message = "Escriba su nombre.")
    @Size(max = 150, message = "El nombre admite hasta 150 caracteres.")
    private String nombre;

    @NotBlank(message = "Escriba un correo para responderle.")
    @Email(message = "El correo no tiene un formato válido.")
    @Size(max = 200, message = "El correo admite hasta 200 caracteres.")
    private String email;

    @NotBlank(message = "Indique el asunto.")
    @Size(max = 100, message = "El asunto admite hasta 100 caracteres.")
    private String asunto;

    @NotBlank(message = "Escriba el mensaje.")
    @Size(min = 10, max = 1000, message = "El mensaje debe tener entre 10 y 1000 caracteres.")
    private String mensaje;
}
