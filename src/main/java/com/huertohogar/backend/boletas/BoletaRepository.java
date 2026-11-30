package com.huertohogar.backend.boletas;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface BoletaRepository extends JpaRepository<Boleta, Long> {
    List<Boleta> findByUsuarioIdOrderByFechaCreacionDesc(Long usuarioId);
    List<Boleta> findAllByOrderByFechaCreacionDesc();
}
