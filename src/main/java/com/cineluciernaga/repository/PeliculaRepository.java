package com.cineluciernaga.repository;

import com.cineluciernaga.domain.Pelicula;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

@Repository
public interface PeliculaRepository extends JpaRepository<Pelicula, Long> {

    public List<Pelicula> findAllByOrderByTituloAsc();

    public List<Pelicula> findByActivaTrueOrderByTituloAsc();

    public long countByActivaTrue();

    //Géneros para el filtro de la cartelera, solo de películas activas
    @Query("SELECT DISTINCT p.genero FROM Pelicula p WHERE p.activa = true ORDER BY p.genero")
    public List<String> buscarGenerosActivos();
}
