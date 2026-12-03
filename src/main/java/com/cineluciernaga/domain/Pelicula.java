package com.cineluciernaga.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.io.Serializable;
import lombok.Data;

@Data
@Entity
@Table(name = "pelicula")
public class Pelicula implements Serializable {

    //Se recomienda añadir un serialVersionUID
    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 150)
    @NotBlank(message = "El título es obligatorio.")
    @Size(max = 150, message = "El título admite hasta 150 caracteres.")
    private String titulo;

    @Column(nullable = false, length = 80)
    @NotBlank(message = "El género es obligatorio.")
    @Size(max = 80, message = "El género admite hasta 80 caracteres.")
    private String genero;

    //SMALLINT UNSIGNED: el driver de MySQL lo reporta como SMALLINT, por eso se mapea con Short
    @Column(name = "duracion_min", nullable = false)
    @NotNull(message = "La duración es obligatoria.")
    @Min(value = 1, message = "La duración debe ser de al menos 1 minuto.")
    @Max(value = 600, message = "La duración no puede pasar de 600 minutos.")
    private Short duracionMin;

    @Column(nullable = false, length = 1000)
    @NotBlank(message = "La sinopsis es obligatoria.")
    @Size(max = 1000, message = "La sinopsis admite hasta 1000 caracteres.")
    private String sinopsis;

    @Column(nullable = false)
    private boolean activa;
}
