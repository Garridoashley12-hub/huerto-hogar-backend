package com.huertohogar.backend.catalogo;
import com.huertohogar.backend.catalogo.producto.ProductoController;
import com.huertohogar.backend.catalogo.producto.ProductoService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import java.util.List;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
@WebMvcTest(ProductoController.class)
class ProductoControllerTest {
    @Autowired MockMvc mvc;
    @MockitoBean ProductoService service;
    @Test
    @WithMockUser
    void listarEsPublicoYDaOk() throws Exception {
        when(service.listar()).thenReturn(List.of());
        mvc.perform(get("/api/v1/productos")).andExpect(status().isOk());
    }
    @Test
    @WithMockUser(roles = "ADMINISTRADOR")
    void crearConDatosInvalidosDa400() throws Exception {
        mvc.perform(post("/api/v1/productos").with(csrf())
                        .contentType("application/json")
                        .content("{\"codigo\":\"\",\"nombre\":\"\"}"))
                .andExpect(status().isBadRequest());
    }
}
