package com.huertohogar.backend.boletas;

import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;
import com.huertohogar.backend.usuarios.Rol;
import com.huertohogar.backend.usuarios.Usuario;
import com.huertohogar.backend.usuarios.UsuarioRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class BoletaIntegrationTest {

    @Autowired MockMvc mvc;
    @Autowired UsuarioRepository usuarios;
    @Autowired PasswordEncoder encoder;
    private final ObjectMapper json = new ObjectMapper();

    // Cada prueba usa sus propios usuarios (con correos distintos a los de las pruebas de seguridad).
    @BeforeEach
    void crearUsuariosDePrueba() {
        crearSiNoExiste("444444444", "cli.boletas@gmail.com", "Cliente1", Rol.CLIENTE);
        crearSiNoExiste("555555555", "ven.boletas@duoc.cl", "Vende123", Rol.VENDEDOR);
        crearSiNoExiste("666666666", "adm.boletas@duoc.cl", "Admin123", Rol.ADMINISTRADOR);
    }

    private void crearSiNoExiste(String rut, String email, String clave, Rol rol) {
        if (usuarios.existsByEmail(email)) return;
        Usuario u = new Usuario();
        u.setRut(rut);
        u.setNombre("Prueba");
        u.setApellido("Boletas");
        u.setEmail(email);
        u.setPasswordHash(encoder.encode(clave));
        u.setRol(rol);
        u.setDireccion("Calle 123");
        u.setComuna("Santiago");
        usuarios.save(u);
    }

    // Hace un login real y devuelve el access token
    private String token(String email, String password) throws Exception {
        String respuesta = mvc.perform(post("/api/v1/auth/login")
                        .contentType("application/json")
                        .content("{\"email\":\"" + email + "\",\"password\":\"" + password + "\"}"))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        JsonNode n = json.readTree(respuesta);
        return n.get("accessToken").asString();
    }

    private String tokenCliente() throws Exception { return token("cli.boletas@gmail.com", "Cliente1"); }
    private String tokenVendedor() throws Exception { return token("ven.boletas@duoc.cl", "Vende123"); }
    private String tokenAdmin() throws Exception { return token("adm.boletas@duoc.cl", "Admin123"); }

    @Test
    void clienteCreaBoletaYRecibe201ConTotalDeBd() throws Exception {
        // Producto 1 = Manzanas Fuji, precio 1200 (seed del catálogo)
        mvc.perform(post("/api/v1/boletas")
                        .header("Authorization", "Bearer " + tokenCliente())
                        .contentType("application/json")
                        .content("{\"items\":[{\"productoId\":1,\"cantidad\":2}]}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.total").value(2400))
                .andExpect(jsonPath("$.estado").value("PENDIENTE"));
    }

    @Test
    void stockInsuficienteDa409() throws Exception {
        mvc.perform(post("/api/v1/boletas")
                        .header("Authorization", "Bearer " + tokenCliente())
                        .contentType("application/json")
                        .content("{\"items\":[{\"productoId\":1,\"cantidad\":999999}]}"))
                .andExpect(status().isConflict());
    }

    @Test
    void vendedorNoPuedeCrearBoletas() throws Exception {
        mvc.perform(post("/api/v1/boletas")
                        .header("Authorization", "Bearer " + tokenVendedor())
                        .contentType("application/json")
                        .content("{\"items\":[{\"productoId\":1,\"cantidad\":1}]}"))
                .andExpect(status().isForbidden());
    }

    @Test
    void vendedorPuedeListarBoletas() throws Exception {
        mvc.perform(get("/api/v1/boletas").header("Authorization", "Bearer " + tokenVendedor()))
                .andExpect(status().isOk());
    }

    @Test
    void clienteNoPuedeListarTodasLasBoletas() throws Exception {
        mvc.perform(get("/api/v1/boletas").header("Authorization", "Bearer " + tokenCliente()))
                .andExpect(status().isForbidden());
    }

    @Test
    void adminCambiaEstadoValido() throws Exception {
        String id = json.readTree(mvc.perform(post("/api/v1/boletas")
                        .header("Authorization", "Bearer " + tokenCliente())
                        .contentType("application/json")
                        .content("{\"items\":[{\"productoId\":2,\"cantidad\":1}]}"))
                .andReturn().getResponse().getContentAsString()).get("id").asString();

        mvc.perform(put("/api/v1/boletas/" + id + "/estado")
                        .header("Authorization", "Bearer " + tokenAdmin())
                        .contentType("application/json")
                        .content("{\"estado\":\"EN_PREPARACION\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.estado").value("EN_PREPARACION"));
    }

    @Test
    void vendedorNoPuedeCambiarEstado() throws Exception {
        mvc.perform(put("/api/v1/boletas/1/estado")
                        .header("Authorization", "Bearer " + tokenVendedor())
                        .contentType("application/json")
                        .content("{\"estado\":\"ENTREGADA\"}"))
                .andExpect(status().isForbidden());
    }
}
