package com.cineluciernaga.domain;

public enum EstadoReserva {
    CONFIRMADA("Confirmada"),
    CANCELADA("Cancelada");

    //Texto que se muestra en las vistas
    private final String etiqueta;

    EstadoReserva(String etiqueta) {
        this.etiqueta = etiqueta;
    }

    public String getEtiqueta() {
        return etiqueta;
    }
}
