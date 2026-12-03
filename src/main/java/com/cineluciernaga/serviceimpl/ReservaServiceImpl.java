package com.cineluciernaga.serviceimpl;

import com.cineluciernaga.domain.EstadoReserva;
import com.cineluciernaga.domain.Funcion;
import com.cineluciernaga.domain.Reserva;
import com.cineluciernaga.domain.Usuario;
import com.cineluciernaga.repository.FuncionRepository;
import com.cineluciernaga.repository.ReservaRepository;
import com.cineluciernaga.repository.UsuarioRepository;
import com.cineluciernaga.service.ReglaNegocioException;
import com.cineluciernaga.service.ReservaService;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ReservaServiceImpl implements ReservaService {

    private final ReservaRepository reservaRepository;
    private final FuncionRepository funcionRepository;
    private final UsuarioRepository usuarioRepository;

    //Inyección por constructor
    public ReservaServiceImpl(ReservaRepository reservaRepository, FuncionRepository funcionRepository,
            UsuarioRepository usuarioRepository) {
        this.reservaRepository = reservaRepository;
        this.funcionRepository = funcionRepository;
        this.usuarioRepository = usuarioRepository;
    }

    //READ_COMMITTED: con REPEATABLE READ (el valor por defecto de MySQL) la suma de entradas
    //leería la foto tomada al inicio de la transacción y no vería la reserva que otra
    //solicitud confirmó mientras esta esperaba el bloqueo, lo que permitía sobreventa
    @Override
    @Transactional(isolation = Isolation.READ_COMMITTED)
    public Reserva reservar(Long funcionId, Integer cantidad, String emailUsuario) {
        if (cantidad == null || cantidad <= 0) {
            throw new ReglaNegocioException("reserva.error.cantidad");
        }

        //Bloqueo pesimista: otra reserva de la misma función espera hasta que esta transacción termine
        Funcion funcion = funcionRepository.buscarParaReservar(funcionId)
                .orElseThrow(() -> new ReglaNegocioException("reserva.error.funcionNoExiste"));
        Usuario usuario = buscarUsuarioActivo(emailUsuario);

        if (!funcion.isActiva()) {
            throw new ReglaNegocioException("reserva.error.funcionInactiva");
        }
        if (!funcion.getPelicula().isActiva()) {
            throw new ReglaNegocioException("reserva.error.peliculaInactiva");
        }
        if (!funcion.getFechaHora().isAfter(LocalDateTime.now())) {
            throw new ReglaNegocioException("reserva.error.funcionPasada");
        }

        //Con la fila bloqueada, la suma ya no puede cambiar antes de guardar
        long confirmadas = reservaRepository.sumarEntradas(funcion.getId(), EstadoReserva.CONFIRMADA);
        long disponibles = funcion.getCapacidad() - confirmadas;
        if (cantidad > disponibles) {
            throw new ReglaNegocioException("reserva.error.sinCupo", Math.max(0, disponibles));
        }

        Reserva reserva = new Reserva();
        reserva.setUsuario(usuario);
        reserva.setFuncion(funcion);
        reserva.setCantidad(cantidad.shortValue());
        reserva.setEstado(EstadoReserva.CONFIRMADA);
        reserva.setFechaCreacion(LocalDateTime.now());
        return reservaRepository.save(reserva);
    }

    @Override
    @Transactional
    public void cancelar(Long reservaId, String emailUsuario) {
        Reserva reserva = consultarPropia(reservaId, emailUsuario);
        if (reserva.getEstado() != EstadoReserva.CONFIRMADA) {
            throw new ReglaNegocioException("reserva.error.yaCancelada");
        }
        if (!reserva.getFuncion().getFechaHora().isAfter(LocalDateTime.now())) {
            throw new ReglaNegocioException("reserva.error.funcionIniciada");
        }
        //El registro se conserva; el cupo se libera porque solo se suman las CONFIRMADAS
        reserva.setEstado(EstadoReserva.CANCELADA);
        reservaRepository.save(reserva);
    }

    @Override
    @Transactional(readOnly = true)
    public Reserva consultarPropia(Long reservaId, String emailUsuario) {
        Reserva reserva = reservaRepository.buscarConDetalle(reservaId)
                .orElseThrow(() -> new ReglaNegocioException("reserva.error.noExiste"));
        if (!reserva.getUsuario().getEmail().equalsIgnoreCase(emailUsuario)) {
            throw new AccessDeniedException("La reserva " + reservaId + " pertenece a otra cuenta.");
        }
        return reserva;
    }

    @Override
    @Transactional(readOnly = true)
    public List<Reserva> listarPropias(String emailUsuario) {
        Usuario usuario = buscarUsuarioActivo(emailUsuario);
        return reservaRepository.findByUsuarioIdOrderByFechaCreacionDescIdDesc(usuario.getId());
    }

    @Override
    @Transactional(readOnly = true)
    public List<Reserva> listarPorUsuario(Long usuarioId) {
        return reservaRepository.findByUsuarioIdOrderByFechaCreacionDescIdDesc(usuarioId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Reserva> listarPorFuncion(Long funcionId) {
        return reservaRepository.buscarPorFuncionConUsuario(funcionId);
    }

    @Override
    @Transactional(readOnly = true)
    public long contarConfirmadas() {
        return reservaRepository.countByEstado(EstadoReserva.CONFIRMADA);
    }

    private Usuario buscarUsuarioActivo(String emailUsuario) {
        return usuarioRepository.findByEmail(emailUsuario)
                .filter(Usuario::isActivo)
                .orElseThrow(() -> new ReglaNegocioException("reserva.error.usuario"));
    }
}
