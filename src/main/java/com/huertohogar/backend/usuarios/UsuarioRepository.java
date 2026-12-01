package com.huertohogar.backend.usuarios;


import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;
// interfaz. Spring Data JPA se encarga de crear la implementacion automaticamente, 
// por lo que no se necesita escribir el codigo SQL para buscar por email o RUT.

public interface UsuarioRepository extends JpaRepository<Usuario, Long> {
Optional<Usuario> findByEmail(String email);
boolean existsByEmail(String email);
boolean existsByRut(String rut);
}