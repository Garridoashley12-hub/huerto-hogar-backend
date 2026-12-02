package com.huertohogar.backend.usuarios;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

// Usuarios de prueba para usar la aplicación. No se cargan en las pruebas automáticas (perfil test),
// porque cada prueba crea sus propios usuarios.
@Component
@Profile("!test")
public class DataInitializerUsuarios implements CommandLineRunner {

    private final UsuarioRepository repo;
    private final PasswordEncoder passwordEncoder;
    private final String passAdmin;
    private final String passVendedor;
    private final String passCliente;

    public DataInitializerUsuarios(UsuarioRepository repo, PasswordEncoder passwordEncoder,
                                   @Value("${SEED_ADMIN_PASSWORD:Admin123}") String passAdmin,
                                   @Value("${SEED_VENDEDOR_PASSWORD:Vende123}") String passVendedor,
                                   @Value("${SEED_CLIENTE_PASSWORD:Cliente1}") String passCliente) {
        this.repo = repo;
        this.passwordEncoder = passwordEncoder;
        this.passAdmin = passAdmin;
        this.passVendedor = passVendedor;
        this.passCliente = passCliente;
    }

    @Override
    public void run(String... args) {
        // Crea cada usuario de prueba sólo si su correo no existe (no duplica ni borra nada).
        crear("111111111", "Administrador", "General", "admin@duoc.cl", passAdmin, Rol.ADMINISTRADOR);
        crear("222222222", "Vendedora", "Tienda", "vendedor@duoc.cl", passVendedor, Rol.VENDEDOR);
        crear("333333333", "Cliente", "Demo", "cliente@gmail.com", passCliente, Rol.CLIENTE);
    }

    private void crear(String rut, String nombre, String apellido, String email, String pass, Rol rol) {
        if (repo.existsByEmail(email) || repo.existsByRut(rut)) return;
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
