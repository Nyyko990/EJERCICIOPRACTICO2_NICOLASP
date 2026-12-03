package com.cineluciernaga.serviceimpl;

import com.cineluciernaga.domain.EstadoReserva;
import com.cineluciernaga.domain.Funcion;
import com.cineluciernaga.domain.Pelicula;
import com.cineluciernaga.repository.FuncionRepository;
import com.cineluciernaga.repository.PeliculaRepository;
import com.cineluciernaga.repository.ReservaRepository;
import com.cineluciernaga.service.FuncionService;
import com.cineluciernaga.service.ReglaNegocioException;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Optional;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class FuncionServiceImpl implements FuncionService {

    private final FuncionRepository funcionRepository;
    private final PeliculaRepository peliculaRepository;
    private final ReservaRepository reservaRepository;

    //Inyección por constructor
    public FuncionServiceImpl(FuncionRepository funcionRepository, PeliculaRepository peliculaRepository,
            ReservaRepository reservaRepository) {
        this.funcionRepository = funcionRepository;
        this.peliculaRepository = peliculaRepository;
        this.reservaRepository = reservaRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<Funcion> listar() {
        List<Funcion> funciones = funcionRepository.findAllByOrderByFechaHoraDesc();
        funciones.forEach(this::calcularCupos);
        return funciones;
    }

    @Override
    @Transactional(readOnly = true)
    public List<Funcion> listarPorPelicula(Long peliculaId) {
        List<Funcion> funciones = funcionRepository.findByPeliculaIdOrderByFechaHoraDesc(peliculaId);
        funciones.forEach(this::calcularCupos);
        return funciones;
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Funcion> consultar(Long id) {
        Optional<Funcion> funcion = funcionRepository.findById(id);
        funcion.ifPresent(this::calcularCupos);
        return funcion;
    }

    @Override
    @Transactional
    public void guardar(Funcion funcion) {
        Long peliculaId = funcion.getPelicula() == null ? null : funcion.getPelicula().getId();
        Pelicula pelicula = peliculaId == null ? null : peliculaRepository.findById(peliculaId).orElse(null);
        if (pelicula == null) {
            throw new ReglaNegocioException("funcion.error.pelicula");
        }
        funcion.setPelicula(pelicula);
        funcion.setSala(funcion.getSala().trim());
        funcion.setFechaHora(funcion.getFechaHora().truncatedTo(ChronoUnit.MINUTES));

        //Se repiten aquí las reglas de la tabla para dar un mensaje claro
        if (funcion.getPrecio().compareTo(BigDecimal.ZERO) < 0) {
            throw new ReglaNegocioException("funcion.error.precio");
        }
        if (funcion.getCapacidad() <= 0) {
            throw new ReglaNegocioException("funcion.error.capacidad");
        }

        //UNIQUE (sala, fecha_hora): una sala no puede tener dos funciones a la misma hora
        boolean salaOcupada = funcion.getId() == null
                ? funcionRepository.existsBySalaAndFechaHora(funcion.getSala(), funcion.getFechaHora())
                : funcionRepository.existsBySalaAndFechaHoraAndIdNot(funcion.getSala(), funcion.getFechaHora(), funcion.getId());
        if (salaOcupada) {
            throw new ReglaNegocioException("funcion.error.salaOcupada");
        }

        if (funcion.getId() == null) {
            if (!funcion.getFechaHora().isAfter(LocalDateTime.now())) {
                throw new ReglaNegocioException("funcion.error.fechaPasada");
            }
            funcion.setActiva(true);
        } else {
            if (!funcionRepository.existsById(funcion.getId())) {
                throw new ReglaNegocioException("funcion.error.noExiste");
            }
            //No se puede bajar la capacidad por debajo de las entradas ya vendidas
            long confirmadas = reservaRepository.sumarEntradas(funcion.getId(), EstadoReserva.CONFIRMADA);
            if (funcion.getCapacidad() < confirmadas) {
                throw new ReglaNegocioException("funcion.error.capacidadMenor", confirmadas);
            }
        }

        try {
            funcionRepository.saveAndFlush(funcion);
        } catch (DataIntegrityViolationException e) {
            //Otro administrador ocupó la sala en ese instante
            throw new ReglaNegocioException("funcion.error.salaOcupada");
        }
    }

    @Override
    @Transactional
    public void desactivar(Long id) {
        Funcion funcion = funcionRepository.findById(id)
                .orElseThrow(() -> new ReglaNegocioException("funcion.error.noExiste"));
        funcion.setActiva(false);
        funcionRepository.save(funcion);
    }

    @Override
    @Transactional(readOnly = true)
    public long contarProximas() {
        return funcionRepository.countByActivaTrueAndFechaHoraAfter(LocalDateTime.now());
    }

    private void calcularCupos(Funcion funcion) {
        long confirmadas = reservaRepository.sumarEntradas(funcion.getId(), EstadoReserva.CONFIRMADA);
        funcion.setCuposDisponibles((int) Math.max(0, funcion.getCapacidad() - confirmadas));
    }
}
