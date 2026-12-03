package com.cineluciernaga.repository;

import com.cineluciernaga.domain.Usuario;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface UsuarioRepository extends JpaRepository<Usuario, Long> {

    //El login busca por correo, esté o no activa la cuenta (la seguridad decide si la deja entrar)
    public Optional<Usuario> findByEmail(String email);

    public boolean existsByEmail(String email);

    public List<Usuario> findAllByOrderByNombreAsc();

    public long countByActivoTrue();
}
