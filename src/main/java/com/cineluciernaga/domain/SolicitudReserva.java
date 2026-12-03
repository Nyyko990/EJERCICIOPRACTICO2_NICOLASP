package com.cineluciernaga.domain;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import java.io.Serializable;
import lombok.Data;

//Datos que envía la tarjeta de la cartelera al pulsar Reservar
@Data
public class SolicitudReserva implements Serializable {

    private static final long serialVersionUID = 1L;

    @NotNull(message = "No se indicó la función.")
    private Long funcionId;

    @NotNull(message = "Indique cuántas entradas quiere.")
    @Min(value = 1, message = "La cantidad de entradas debe ser mayor a 0.")
    private Integer cantidad;
}
