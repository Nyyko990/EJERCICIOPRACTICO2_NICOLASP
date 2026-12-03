package com.cineluciernaga.repository;

import com.cineluciernaga.domain.Funcion;
import jakarta.persistence.LockModeType;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface FuncionRepository extends JpaRepository<Funcion, Long> {

    //Consulta de la cartelera: la visibilidad (futura, activa, película activa) se aplica siempre
    //y cada filtro se ignora cuando su parámetro llega nulo
    @Query("SELECT f FROM Funcion f JOIN FETCH f.pelicula p "
            + "WHERE f.activa = true AND p.activa = true AND f.fechaHora > :ahora "
            + "AND (:desde IS NULL OR f.fechaHora >= :desde) "
            + "AND (:hasta IS NULL OR f.fechaHora < :hasta) "
            + "AND (:genero IS NULL OR p.genero = :genero) "
            + "AND (:titulo IS NULL OR LOWER(p.titulo) LIKE LOWER(CONCAT('%', :titulo, '%'))) "
            + "ORDER BY f.fechaHora ASC")
    public List<Funcion> buscarCartelera(@Param("ahora") LocalDateTime ahora,
            @Param("desde") LocalDateTime desde,
            @Param("hasta") LocalDateTime hasta,
            @Param("genero") String genero,
            @Param("titulo") String titulo);

    //Bloquea la fila de la función (SELECT ... FOR UPDATE) mientras dura la transacción de la reserva,
    //así dos reservas simultáneas sobre la misma función se atienden una después de la otra
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT f FROM Funcion f WHERE f.id = :id")
    public Optional<Funcion> buscarParaReservar(@Param("id") Long id);

    public List<Funcion> findAllByOrderByFechaHoraDesc();

    public List<Funcion> findByPeliculaIdOrderByFechaHoraDesc(Long peliculaId);

    public boolean existsBySalaAndFechaHora(String sala, LocalDateTime fechaHora);

    public boolean existsBySalaAndFechaHoraAndIdNot(String sala, LocalDateTime fechaHora, Long id);

    public long countByActivaTrueAndFechaHoraAfter(LocalDateTime fecha);
}
