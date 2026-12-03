package com.cineluciernaga.serviceimpl;

import com.cineluciernaga.domain.Pelicula;
import com.cineluciernaga.repository.PeliculaRepository;
import com.cineluciernaga.service.PeliculaService;
import com.cineluciernaga.service.ReglaNegocioException;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class PeliculaServiceImpl implements PeliculaService {

    private final PeliculaRepository peliculaRepository;

    //Inyección por constructor
    public PeliculaServiceImpl(PeliculaRepository peliculaRepository) {
        this.peliculaRepository = peliculaRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<Pelicula> listar() {
        return peliculaRepository.findAllByOrderByTituloAsc();
    }

    @Override
    @Transactional(readOnly = true)
    public List<Pelicula> listarActivas() {
        return peliculaRepository.findByActivaTrueOrderByTituloAsc();
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Pelicula> consultar(Long id) {
        return peliculaRepository.findById(id);
    }

    @Override
    @Transactional
    public void guardar(Pelicula pelicula) {
        pelicula.setTitulo(pelicula.getTitulo().trim());
        pelicula.setGenero(pelicula.getGenero().trim());
        pelicula.setSinopsis(pelicula.getSinopsis().trim());
        if (pelicula.getId() == null) {
            //Una película nueva entra activa a la cartelera
            pelicula.setActiva(true);
        } else if (!peliculaRepository.existsById(pelicula.getId())) {
            throw new ReglaNegocioException("pelicula.error.noExiste");
        }
        peliculaRepository.save(pelicula);
    }

    @Override
    @Transactional
    public void desactivar(Long id) {
        Pelicula pelicula = peliculaRepository.findById(id)
                .orElseThrow(() -> new ReglaNegocioException("pelicula.error.noExiste"));
        pelicula.setActiva(false);
        peliculaRepository.save(pelicula);
    }

    @Override
    @Transactional(readOnly = true)
    public long contarActivas() {
        return peliculaRepository.countByActivaTrue();
    }
}
