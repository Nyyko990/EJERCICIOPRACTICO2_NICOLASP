package com.cineluciernaga.service;

import com.cineluciernaga.domain.Funcion;
import java.time.LocalDate;
import java.util.List;

public interface CarteleraService {

    //Funciones visibles al público; cualquier filtro nulo o vacío se ignora
    public List<Funcion> buscar(LocalDate desde, LocalDate hasta, String genero, String titulo);

    public List<Funcion> proximas(int cantidad);

    public List<String> listarGeneros();
}
