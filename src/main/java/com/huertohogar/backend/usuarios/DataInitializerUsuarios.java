package com.huertohogar.backend.usuarios;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class DataInitializerUsuarios implements CommandLineRunner {
    private final UsuarioRepository repo;
    private final PasswordEncoder passwordEncoder;
    private final String passAdmin;
    private final String passVendedor;
    private final String passCliente;

    public DataInitializerUsuarios(UsuarioRepository repo, PasswordEncoder passwordEncoder,
                                   @Value("${SEED_ADMIN_PASSWORD:Admin123!}") String passAdmin,
                                   @Value("${SEED_VENDEDOR_PASSWORD:Vende123!}") String passVendedor,
                                   @Value("${SEED_CLIENTE_PASSWORD:Cliente123!}") String passCliente) {
        this.repo = repo;
        this.passwordEncoder = passwordEncoder;
        this.passAdmin = passAdmin;
        this.passVendedor = passVendedor;
        this.passCliente = passCliente;
    }

    @Override
    public void run(String... args) {
        if (repo.count() > 0) return;
        crear("11.111.111-1", "Administrador", "General", "admin@huertohogar.cl", passAdmin, Rol.ADMINISTRADOR);
        crear("22.222.222-2", "Vendedora", "Tienda", "vendedor@huertohogar.cl", passVendedor, Rol.VENDEDOR);
        crear("33.333.333-3", "Cliente", "Demo", "cliente@huertohogar.cl", passCliente, Rol.CLIENTE);
    }

    private void crear(String rut, String nombre, String apellido, String email, String pass, Rol rol) {
        Usuario u = new Usuario();
        u.setRut(rut);
        u.setNombre(nombre);
        u.setApellido(apellido);
        u.setEmail(email);
        u.setPasswordHash(passwordEncoder.encode(pass));
        u.setRol(rol);
        u.setDireccion("Av. Demo 123");
        u.setComuna("Santiago");
        repo.save(u);
    }
}