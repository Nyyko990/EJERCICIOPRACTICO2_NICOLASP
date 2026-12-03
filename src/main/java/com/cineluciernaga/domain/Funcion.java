package com.cineluciernaga.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.Transient;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

@Data
@Entity
@Table(name = "funcion")
public class Funcion implements Serializable {

    //Se recomienda añadir un serialVersionUID
    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "pelicula_id", nullable = false)
    @NotNull(message = "Debe seleccionar una película.")
    private Pelicula pelicula;

    @Column(nullable = false, length = 50)
    @NotBlank(message = "La sala es obligatoria.")
    @Size(max = 50, message = "La sala admite hasta 50 caracteres.")
    private String sala;

    //El patrón coincide con el formato del input datetime-local
    @Column(name = "fecha_hora", nullable = false)
    @NotNull(message = "La fecha y hora son obligatorias.")
    @DateTimeFormat(pattern = "yyyy-MM-dd'T'HH:mm")
    private LocalDateTime fechaHora;

    @Column(nullable = false, precision = 10, scale = 2)
    @NotNull(message = "El precio es obligatorio.")
    @DecimalMin(value = "0.00", message = "El precio no puede ser negativo.")
    @Digits(integer = 8, fraction = 2, message = "El precio admite 8 enteros y 2 decimales.")
    private BigDecimal precio;

    @Column(nullable = false)
    @NotNull(message = "La capacidad es obligatoria.")
    @Min(value = 1, message = "La capacidad debe ser mayor a 0.")
    @Max(value = 1000, message = "La capacidad no puede pasar de 1000 asientos.")
    private Short capacidad;

    @Column(nullable = false)
    private boolean activa;

    //No es columna: el servicio la calcula con las entradas confirmadas
    @Transient
    private Integer cuposDisponibles;
}
