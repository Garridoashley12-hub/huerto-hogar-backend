package com.huertohogar.backend.security;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.huertohogar.backend.auth.dto.AuthResponse;
import com.huertohogar.backend.auth.dto.LoginRequest;
import com.huertohogar.backend.usuarios.Rol;
import com.huertohogar.backend.usuarios.Usuario;
import com.huertohogar.backend.usuarios.UsuarioRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.transaction.annotation.Transactional;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class AuthIntegrationTest {

    @Autowired
    private MockMvc mockMvc;
    
    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    private final ObjectMapper objectMapper = new ObjectMapper();

    @BeforeEach
    void setUp() {
    }

    private Usuario crearUsuario(String email, String password, Rol rol) {
        Usuario u = new Usuario();
        u.setRut("111111111");
        u.setNombre("Test");
        u.setApellido("User");
        u.setEmail(email);
        u.setPasswordHash(passwordEncoder.encode(password));
        u.setRol(rol);
        u.setDireccion("Calle 123");
        u.setComuna("Santiago");
        return usuarioRepository.save(u);
    }

    private String hacerLogin(String email, String password) throws Exception {
        MvcResult result = mockMvc.perform(post("/api/v1/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(new LoginRequest(email, password))))
                .andReturn();

        String json = result.getResponse().getContentAsString();
        AuthResponse response = objectMapper.readValue(json, AuthResponse.class);
        return response.accessToken();
    }

    @Test
    void loginCorrectoDevuelveTokens() throws Exception {
        crearUsuario("cliente@gmail.com", "Cliente1", Rol.CLIENTE);

        mockMvc.perform(post("/api/v1/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(new LoginRequest("cliente@gmail.com", "Cliente1"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.accessToken").exists())
                .andExpect(jsonPath("$.refreshToken").exists())
                .andExpect(jsonPath("$.usuario.email").value("cliente@gmail.com"));
    }

    @Test
    void loginIncorrectoDevuelve401() throws Exception {
        crearUsuario("cliente@gmail.com", "Cliente1", Rol.CLIENTE);

        mockMvc.perform(post("/api/v1/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(new LoginRequest("cliente@gmail.com", "password-incorrecta"))))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void peticionSinTokenDevuelve401() throws Exception {
        mockMvc.perform(get("/api/v1/usuarios"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void clienteNoPuedeAccederAUsuariosDevuelve403() throws Exception {
        crearUsuario("cliente@gmail.com", "Cliente1", Rol.CLIENTE);
        String token = hacerLogin("cliente@gmail.com", "Cliente1");

        mockMvc.perform(get("/api/v1/usuarios")
                .header("Authorization", "Bearer " + token))
                .andExpect(status().isForbidden());
    }

    @Test
    void adminPuedeAccederAUsuariosDevuelve200() throws Exception {
        crearUsuario("admin@duoc.cl", "Admin123", Rol.ADMINISTRADOR);
        String token = hacerLogin("admin@duoc.cl", "Admin123");

        mockMvc.perform(get("/api/v1/usuarios")
                .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk());
    }

    @Test
    void endpointMeDevuelveUsuarioActual() throws Exception {
        crearUsuario("cliente@gmail.com", "Cliente1", Rol.CLIENTE);
        String token = hacerLogin("cliente@gmail.com", "Cliente1");

        mockMvc.perform(get("/api/v1/auth/me")
                .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value("cliente@gmail.com"));
    }

    @Test
    void rotacionDeRefreshTokenFunciona() throws Exception {
        crearUsuario("cliente@gmail.com", "Cliente1", Rol.CLIENTE);

        MvcResult loginResult = mockMvc.perform(post("/api/v1/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(new LoginRequest("cliente@gmail.com", "Cliente1"))))
                .andReturn();

        String json = loginResult.getResponse().getContentAsString();
        AuthResponse loginResponse = objectMapper.readValue(json, AuthResponse.class);
        String refreshToken = loginResponse.refreshToken();

        MvcResult refreshResult = mockMvc.perform(post("/api/v1/auth/refresh")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"refreshToken\":\"" + refreshToken + "\"}"))
                .andReturn();

        assertEquals(200, refreshResult.getResponse().getStatus());

        String refreshJson = refreshResult.getResponse().getContentAsString();
        AuthResponse refreshResponse = objectMapper.readValue(refreshJson, AuthResponse.class);
        String nuevoRefresh = refreshResponse.refreshToken();
        assertNotEquals(refreshToken, nuevoRefresh);

        mockMvc.perform(post("/api/v1/auth/refresh")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"refreshToken\":\"" + refreshToken + "\"}"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void productosSonPublicos() throws Exception {
        mockMvc.perform(get("/api/v1/productos"))
                .andExpect(status().isOk());
    }
}