package com.cineluciernaga.service;

import com.cineluciernaga.domain.Rol;
import com.cineluciernaga.domain.Usuario;
import java.util.List;
import java.util.Optional;

public interface UsuarioService {

    public List<Usuario> listar();

    public Optional<Usuario> consultar(Long id);

    public Optional<Usuario> buscarPorEmail(String email);

    public List<Rol> listarRoles();

    //Crea o edita una cuenta desde la administración
    public void guardar(Usuario usuario, String emailAdministrador);

    //Registro público: siempre queda con rol USUARIO
    public void registrar(Usuario usuario);

    //Las cuentas no se borran, se desactivan
    public void desactivar(Long id, String emailAdministrador);

    public long contarActivos();
}
