package com.cineluciernaga.service;

import com.cineluciernaga.domain.Reserva;
import java.util.List;

public interface ReservaService {

    public Reserva reservar(Long funcionId, Integer cantidad, String emailUsuario);

    public void cancelar(Long reservaId, String emailUsuario);

    //Falla con acceso denegado si la reserva es de otra persona
    public Reserva consultarPropia(Long reservaId, String emailUsuario);

    public List<Reserva> listarPropias(String emailUsuario);

    public List<Reserva> listarPorUsuario(Long usuarioId);

    public List<Reserva> listarPorFuncion(Long funcionId);

    public long contarConfirmadas();
}
