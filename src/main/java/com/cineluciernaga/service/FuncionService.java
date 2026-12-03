package com.cineluciernaga.service;

import com.cineluciernaga.domain.Funcion;
import java.util.List;
import java.util.Optional;

public interface FuncionService {

    public List<Funcion> listar();

    public List<Funcion> listarPorPelicula(Long peliculaId);

    public Optional<Funcion> consultar(Long id);

    public void guardar(Funcion funcion);

    //Las funciones no se borran: así se conserva el historial de reservas
    public void desactivar(Long id);

    public long contarProximas();
}
