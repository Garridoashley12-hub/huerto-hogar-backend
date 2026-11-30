package com.huertohogar.backend.security;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface RefreshTokenRepository extends JpaRepository<RefreshToken, Long> {
    Optional<RefreshToken> findByTokenHash(String tokenHash);
    List<RefreshToken> findByUsuarioId(Long usuarioId);
}


//permite a spring buscar tokens por su huella (para validarlos) o 
// por el ID del usuario (para cerrar todas sus sesiones si es necesario).