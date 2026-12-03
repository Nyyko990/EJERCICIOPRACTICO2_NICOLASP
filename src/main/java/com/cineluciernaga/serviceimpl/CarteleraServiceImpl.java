package com.cineluciernaga.serviceimpl;

import com.cineluciernaga.domain.EstadoReserva;
import com.cineluciernaga.domain.Funcion;
import com.cineluciernaga.repository.FuncionRepository;
import com.cineluciernaga.repository.PeliculaRepository;
import com.cineluciernaga.repository.ReservaRepository;
import com.cineluciernaga.service.CarteleraService;
import com.cineluciernaga.service.ReglaNegocioException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CarteleraServiceImpl implements CarteleraService {

    private final FuncionRepository funcionRepository;
    private final PeliculaRepository peliculaRepository;
    private final ReservaRepository reservaRepository;

    //Inyección por constructor
    public CarteleraServiceImpl(FuncionRepository funcionRepository, PeliculaRepository peliculaRepository,
            ReservaRepository reservaRepository) {
        this.funcionRepository = funcionRepository;
        this.peliculaRepository = peliculaRepository;
        this.reservaRepository = reservaRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<Funcion> buscar(LocalDate desde, LocalDate hasta, String genero, String titulo) {
        if (desde != null && hasta != null && desde.isAfter(hasta)) {
            throw new ReglaNegocioException("cartelera.error.fechas");
        }
        //El rango incluye el día completo de "hasta"
        LocalDateTime inicio = desde == null ? null : desde.atStartOfDay();
        LocalDateTime fin = hasta == null ? null : hasta.plusDays(1).atStartOfDay();

        List<Funcion> funciones = funcionRepository.buscarCartelera(LocalDateTime.now(),
                inicio, fin, textoONulo(genero), textoONulo(titulo));
        funciones.forEach(this::calcularCupos);
        return funciones;
    }

    @Override
    @Transactional(readOnly = true)
    public List<Funcion> proximas(int cantidad) {
        List<Funcion> funciones = buscar(null, null, null, null);
        return funciones.subList(0, Math.min(cantidad, funciones.size()));
    }

    @Override
    @Transactional(readOnly = true)
    public List<String> listarGeneros() {
        return peliculaRepository.buscarGenerosActivos();
    }

    private void calcularCupos(Funcion funcion) {
        long confirmadas = reservaRepository.sumarEntradas(funcion.getId(), EstadoReserva.CONFIRMADA);
        funcion.setCuposDisponibles((int) Math.max(0, funcion.getCapacidad() - confirmadas));
    }

    //Un filtro vacío se trata como "sin filtro"
    private String textoONulo(String texto) {
        return texto == null || texto.isBlank() ? null : texto.trim();
    }
}
