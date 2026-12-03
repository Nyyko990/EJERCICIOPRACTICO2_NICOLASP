package com.cineluciernaga.serviceimpl;

import com.cineluciernaga.domain.Rol;
import com.cineluciernaga.domain.Usuario;
import com.cineluciernaga.repository.RolRepository;
import com.cineluciernaga.repository.UsuarioRepository;
import com.cineluciernaga.service.ReglaNegocioException;
import com.cineluciernaga.service.UsuarioService;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Optional;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UsuarioServiceImpl implements UsuarioService {

    private static final String ROL_REGISTRO = "USUARIO";
    private static final int LARGO_MINIMO_CLAVE = 8;
    private static final int LARGO_MAXIMO_CLAVE = 72;

    private final UsuarioRepository usuarioRepository;
    private final RolRepository rolRepository;
    private final PasswordEncoder passwordEncoder;

    //Inyección por constructor
    public UsuarioServiceImpl(UsuarioRepository usuarioRepository, RolRepository rolRepository,
            PasswordEncoder passwordEncoder) {
        this.usuarioRepository = usuarioRepository;
        this.rolRepository = rolRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional(readOnly = true)
    public List<Usuario> listar() {
        return usuarioRepository.findAllByOrderByNombreAsc();
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Usuario> consultar(Long id) {
        return usuarioRepository.findById(id);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Usuario> buscarPorEmail(String email) {
        return usuarioRepository.findByEmail(normalizarEmail(email));
    }

    @Override
    @Transactional(readOnly = true)
    public List<Rol> listarRoles() {
        return rolRepository.findAllByOrderByNombreAsc();
    }

    @Override
    @Transactional
    public void guardar(Usuario usuario, String emailAdministrador) {
        usuario.setEmail(normalizarEmail(usuario.getEmail()));
        usuario.setNombre(usuario.getNombre().trim());

        //El rol tiene que existir en la tabla rol
        Long rolId = usuario.getRol() == null ? null : usuario.getRol().getId();
        Rol rol = rolId == null ? null : rolRepository.findById(rolId).orElse(null);
        if (rol == null) {
            throw new ReglaNegocioException("usuario.error.rol");
        }
        usuario.setRol(rol);
        validarEmailUnico(usuario);

        if (usuario.getId() == null) {
            //Cuenta nueva: la clave es obligatoria y la cuenta nace activa
            usuario.setPassword(encriptarClaveNueva(usuario.getPassword()));
            usuario.setActivo(true);
        } else {
            Usuario existente = usuarioRepository.findById(usuario.getId())
                    .orElseThrow(() -> new ReglaNegocioException("usuario.error.noExiste"));

            //El administrador no puede desactivarse ni quitarse el rol a sí mismo
            if (existente.getEmail().equals(normalizarEmail(emailAdministrador))) {
                if (!usuario.isActivo()) {
                    throw new ReglaNegocioException("usuario.error.autoDesactivar");
                }
                if (!existente.getRol().getId().equals(rol.getId())) {
                    throw new ReglaNegocioException("usuario.error.autoRol");
                }
            }

            if (usuario.getPassword() == null || usuario.getPassword().isBlank()) {
                //Clave vacía: se conserva el hash actual tal cual, sin volver a encriptarlo
                usuario.setPassword(existente.getPassword());
            } else {
                usuario.setPassword(encriptarClaveNueva(usuario.getPassword()));
            }
        }
        usuarioRepository.save(usuario);
    }

    @Override
    @Transactional
    public void registrar(Usuario usuario) {
        usuario.setId(null);
        usuario.setEmail(normalizarEmail(usuario.getEmail()));
        usuario.setNombre(usuario.getNombre().trim());
        validarEmailUnico(usuario);

        //El registro público asigna el rol USUARIO sin importar lo que llegue en el formulario
        Rol rolUsuario = rolRepository.findByNombre(ROL_REGISTRO)
                .orElseThrow(() -> new ReglaNegocioException("usuario.error.rol"));
        usuario.setRol(rolUsuario);
        usuario.setPassword(encriptarClaveNueva(usuario.getPassword()));
        usuario.setActivo(true);
        usuarioRepository.save(usuario);
    }

    @Override
    @Transactional
    public void desactivar(Long id, String emailAdministrador) {
        Usuario usuario = usuarioRepository.findById(id)
                .orElseThrow(() -> new ReglaNegocioException("usuario.error.noExiste"));
        if (usuario.getEmail().equals(normalizarEmail(emailAdministrador))) {
            throw new ReglaNegocioException("usuario.error.autoDesactivar");
        }
        usuario.setActivo(false);
        usuarioRepository.save(usuario);
    }

    @Override
    @Transactional(readOnly = true)
    public long contarActivos() {
        return usuarioRepository.countByActivoTrue();
    }

    //El correo es único: se rechaza si ya lo usa otra cuenta
    private void validarEmailUnico(Usuario usuario) {
        Optional<Usuario> mismoEmail = usuarioRepository.findByEmail(usuario.getEmail());
        if (mismoEmail.isPresent() && !mismoEmail.get().getId().equals(usuario.getId())) {
            throw new ReglaNegocioException("usuario.error.emailDuplicado", usuario.getEmail());
        }
    }

    private String encriptarClaveNueva(String clave) {
        if (clave == null || clave.isBlank()) {
            throw new ReglaNegocioException("usuario.error.claveObligatoria");
        }
        if (clave.length() < LARGO_MINIMO_CLAVE) {
            throw new ReglaNegocioException("usuario.error.claveCorta", LARGO_MINIMO_CLAVE);
        }
        //BCrypt solo usa los primeros 72 bytes de la clave
        if (clave.getBytes(StandardCharsets.UTF_8).length > LARGO_MAXIMO_CLAVE) {
            throw new ReglaNegocioException("usuario.error.claveLarga", LARGO_MAXIMO_CLAVE);
        }
        return passwordEncoder.encode(clave);
    }

    private String normalizarEmail(String email) {
        return email == null ? null : email.trim().toLowerCase();
    }
}
