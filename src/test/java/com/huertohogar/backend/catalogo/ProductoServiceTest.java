package com.huertohogar.backend.catalogo;
import com.huertohogar.backend.catalogo.categoria.Categoria;
import com.huertohogar.backend.catalogo.categoria.CategoriaRepository;
import com.huertohogar.backend.catalogo.producto.Producto;
import com.huertohogar.backend.catalogo.producto.ProductoRepository;
import com.huertohogar.backend.catalogo.producto.ProductoService;
import com.huertohogar.backend.catalogo.producto.dto.ProductoRequest;
import com.huertohogar.backend.common.RecursoNoEncontradoException;
import com.huertohogar.backend.common.ReglaNegocioException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.math.BigDecimal;
import java.util.Optional;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
@ExtendWith(MockitoExtension.class)
class ProductoServiceTest {
    @Mock ProductoRepository productoRepository;
    @Mock CategoriaRepository categoriaRepository;
    @InjectMocks ProductoService service;
    private ProductoRequest requestValido() {
        return new ProductoRequest("FR009", "Mango", "Mango dulce", new BigDecimal("1800"),
                "kilo", 10, 3, "/img/mango.jpg", 1L);
    }
    @Test
    void crearProductoValidoLoGuarda() {
        when(productoRepository.existsByCodigo("FR009")).thenReturn(false);
        when(categoriaRepository.findById(1L)).thenReturn(Optional.of(new Categoria("Frutas Frescas")));
        when(productoRepository.save(any(Producto.class))).thenAnswer(inv -> inv.getArgument(0));
        var respuesta = service.crear(requestValido());
        assertEquals("FR009", respuesta.codigo());
        assertEquals("Frutas Frescas", respuesta.categoriaNombre());
        assertFalse(respuesta.alertaStock());
        verify(productoRepository).save(any(Producto.class));
    }
    @Test
    void codigoDuplicadoLanzaReglaNegocio() {
        when(productoRepository.existsByCodigo("FR009")).thenReturn(true);
        assertThrows(ReglaNegocioException.class, () -> service.crear(requestValido()));
        verify(productoRepository, never()).save(any());
    }
    @Test
    void categoriaInexistenteLanzaNoEncontrado() {
        when(productoRepository.existsByCodigo("FR009")).thenReturn(false);
        when(categoriaRepository.findById(1L)).thenReturn(Optional.empty());
        assertThrows(RecursoNoEncontradoException.class, () -> service.crear(requestValido()));
    }
    @Test
    void obtenerInexistenteLanzaNoEncontrado() {
        when(productoRepository.findById(99L)).thenReturn(Optional.empty());
        assertThrows(RecursoNoEncontradoException.class, () -> service.obtener(99L));
    }
    @Test
    void alertaStockSeActivaCuandoStockBajaDelCritico() {
        when(productoRepository.existsByCodigo("FR009")).thenReturn(false);
        when(categoriaRepository.findById(1L)).thenReturn(Optional.of(new Categoria("Frutas Frescas")));
        when(productoRepository.save(any(Producto.class))).thenAnswer(inv -> inv.getArgument(0));
        var req = new ProductoRequest("FR009", "Mango", null, new BigDecimal("1800"),
                "kilo", 2, 5, null, 1L);
        assertTrue(service.crear(req).alertaStock());
    }
}
