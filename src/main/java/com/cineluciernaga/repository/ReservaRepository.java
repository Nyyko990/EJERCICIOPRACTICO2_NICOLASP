package com.cineluciernaga.repository;

import com.cineluciernaga.domain.EstadoReserva;
import com.cineluciernaga.domain.Reserva;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface ReservaRepository extends JpaRepository<Reserva, Long> {

    //Consulta derivada: reservas de un usuario, la más reciente primero
    public List<Reserva> findByUsuarioIdOrderByFechaCreacionDescIdDesc(Long usuarioId);

    //Carga la reserva con su usuario, función y película en una sola consulta (evita LazyInitializationException)
    @Query("SELECT r FROM Reserva r "
            + "JOIN FETCH r.usuario u "
            + "JOIN FETCH r.funcion f "
            + "JOIN FETCH f.pelicula p "
            + "WHERE r.id = :id")
    public Optional<Reserva> buscarConDetalle(@Param("id") Long id);

    //Reservas de una función con el usuario cargado, para el historial del administrador
    @Query("SELECT r FROM Reserva r JOIN FETCH r.usuario u "
            + "WHERE r.funcion.id = :funcionId ORDER BY r.fechaCreacion DESC")
    public List<Reserva> buscarPorFuncionConUsuario(@Param("funcionId") Long funcionId);

    //Entradas de una función en un estado; con CONFIRMADA da los asientos ocupados
    @Query("SELECT COALESCE(SUM(r.cantidad), 0L) FROM Reserva r "
            + "WHERE r.funcion.id = :funcionId AND r.estado = :estado")
    public Long sumarEntradas(@Param("funcionId") Long funcionId, @Param("estado") EstadoReserva estado);

    public boolean existsByFuncionId(Long funcionId);

    public long countByEstado(EstadoReserva estado);
}
