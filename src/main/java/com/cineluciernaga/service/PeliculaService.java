package com.cineluciernaga.service;

import com.cineluciernaga.domain.Pelicula;
import java.util.List;
import java.util.Optional;

public interface PeliculaService {

    public List<Pelicula> listar();

    public List<Pelicula> listarActivas();

    public Optional<Pelicula> consultar(Long id);

    public void guardar(Pelicula pelicula);

    public void desactivar(Long id);

    public long contarActivas();
}
