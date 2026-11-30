package com.huertohogar.backend.usuarios;

import com.huertohogar.backend.auth.dto.UsuarioResponse;
import com.huertohogar.backend.common.RecursoNoEncontradoException;
import com.huertohogar.backend.common.ReglaNegocioException;
import com.huertohogar.backend.usuarios.dto.UsuarioRequest;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class UsuarioService {
    private final UsuarioRepository repo;
    private final PasswordEncoder passwordEncoder;

    public UsuarioService(UsuarioRepository repo, PasswordEncoder passwordEncoder) {
        this.repo = repo;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional(readOnly = true)
    public List<UsuarioResponse> listar() {
        return repo.findAll().stream().map(UsuarioResponse::de).toList();
    }

    @Transactional(readOnly = true)
    public UsuarioResponse obtener(Long id) {
        return UsuarioResponse.de(buscar(id));
    }

    @Transactional
    public UsuarioResponse crear(UsuarioRequest req) {
        if (req.password() == null || req.password().isBlank()) {
            throw new ReglaNegocioException("La contraseña es obligatoria al crear un usuario");
        }
        if (repo.existsByEmail(req.email())) throw new ReglaNegocioException("El email ya está registrado");
        if (repo.existsByRut(req.rut())) throw new ReglaNegocioException("El RUT ya está registrado");
        
        Usuario u = new Usuario();
        aplicar(u, req);
        u.setPasswordHash(passwordEncoder.encode(req.password()));
        return UsuarioResponse.de(repo.save(u));
    }

    @Transactional
    public UsuarioResponse actualizar(Long id, UsuarioRequest req) {
        Usuario u = buscar(id);
        aplicar(u, req);
        if (req.password() != null && !req.password().isBlank()) {
            u.setPasswordHash(passwordEncoder.encode(req.password()));
        }
        return UsuarioResponse.de(u);
    }

    @Transactional
    public void eliminar(Long id, Long idSolicitante) {
        if (id.equals(idSolicitante)) {
            throw new ReglaNegocioException("No puedes eliminar tu propio usuario");
        }
        repo.delete(buscar(id));
    }

    private void aplicar(Usuario u, UsuarioRequest req) {
        u.setRut(req.rut());
        u.setNombre(req.nombre().trim());
        u.setApellido(req.apellido().trim());
        u.setEmail(req.email().trim().toLowerCase());
        u.setRol(req.rol());
        u.setDireccion(req.direccion());
        u.setComuna(req.comuna());
    }

    private Usuario buscar(Long id) {
        return repo.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Usuario no encontrado: " + id));
    }
}