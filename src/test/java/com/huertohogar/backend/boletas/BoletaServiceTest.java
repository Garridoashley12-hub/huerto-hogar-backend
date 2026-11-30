package com.huertohogar.backend.boletas;

import com.huertohogar.backend.boletas.dto.BoletaResponse;
import com.huertohogar.backend.boletas.dto.CrearBoletaRequest;
import com.huertohogar.backend.boletas.dto.ItemBoletaRequest;
import com.huertohogar.backend.catalogo.producto.Producto;
import com.huertohogar.backend.common.ReglaNegocioException;
import com.huertohogar.backend.usuarios.Usuario;
import com.huertohogar.backend.usuarios.UsuarioRepository;
import jakarta.persistence.EntityManager;
import jakarta.persistence.LockModeType;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class BoletaServiceTest {

    @Mock BoletaRepository boletaRepository;
    @Mock UsuarioRepository usuarioRepository;
    @Mock EntityManager em;
    @InjectMocks BoletaService service;

    // Usuario y Producto no reciben id por constructor (lo asigna la BD).
    // En la prueba lo fijamos con reflexión.
    private static void fijarId(Object entidad, Long id) {
        try {
            var campo = entidad.getClass().getDeclaredField("id");
            campo.setAccessible(true);
            campo.set(entidad, id);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException(e);
        }
    }

    private Usuario cliente() {
        Usuario u = new Usuario();
        fijarId(u, 1L);
        u.setNombre("Cliente");
        u.setApellido("Demo");
        return u;
    }

    private Producto producto(long id, String nombre, int precio, int stock) {
        Producto p = new Producto();
        fijarId(p, id);
        p.setCodigo("P" + id);
        p.setNombre(nombre);
        p.setPrecio(BigDecimal.valueOf(precio));
        p.setStock(stock);
        p.setStockCritico(1);
        return p;
    }

    @Test
    void elTotalSeCalculaDesdeLaBd() {
        when(usuarioRepository.findById(1L)).thenReturn(Optional.of(cliente()));
        when(em.find(eq(Producto.class), eq(10L), any(LockModeType.class)))
                .thenReturn(producto(10L, "Manzana", 1200, 50));
        when(boletaRepository.save(any(Boleta.class))).thenAnswer(inv -> inv.getArgument(0));

        BoletaResponse r = service.crear(1L, new CrearBoletaRequest(List.of(new ItemBoletaRequest(10L, 2))));

        assertEquals(0, new BigDecimal("2400").compareTo(r.total()));
        assertEquals(0, new BigDecimal("1200").compareTo(r.detalles().get(0).precioUnitario()));
    }

    @Test
    void stockInsuficienteLanzaReglaNegocioYNoDescuentaNada() {
        Producto p = producto(10L, "Manzana", 1200, 1);
        when(usuarioRepository.findById(1L)).thenReturn(Optional.of(cliente()));
        when(em.find(eq(Producto.class), eq(10L), any(LockModeType.class))).thenReturn(p);

        var req = new CrearBoletaRequest(List.of(new ItemBoletaRequest(10L, 5)));

        assertThrows(ReglaNegocioException.class, () -> service.crear(1L, req));
        assertEquals(1, p.getStock());
        verify(boletaRepository, never()).save(any());
    }

    @Test
    void mismoProductoDosVecesSeConsolida() {
        Producto p = producto(10L, "Manzana", 1200, 50);
        when(usuarioRepository.findById(1L)).thenReturn(Optional.of(cliente()));
        when(em.find(eq(Producto.class), eq(10L), any(LockModeType.class))).thenReturn(p);
        when(boletaRepository.save(any(Boleta.class))).thenAnswer(inv -> inv.getArgument(0));

        var req = new CrearBoletaRequest(List.of(
                new ItemBoletaRequest(10L, 2),
                new ItemBoletaRequest(10L, 3)));
        BoletaResponse r = service.crear(1L, req);

        assertEquals(1, r.detalles().size());
        assertEquals(5, r.detalles().get(0).cantidad());
        assertEquals(45, p.getStock());
    }

    @Test
    void cancelarRestauraStock() {
        Producto p = producto(10L, "Manzana", 1200, 45);
        Usuario u = cliente();
        Boleta b = new Boleta();
        b.setUsuario(u);
        b.agregarDetalle(new DetalleBoleta(p, 5, p.getPrecio()));
        b.setEstado(EstadoBoleta.PENDIENTE);
        when(boletaRepository.findById(7L)).thenReturn(Optional.of(b));
        when(em.find(eq(Producto.class), eq(10L), any(LockModeType.class))).thenReturn(p);

        service.cambiarEstado(7L, EstadoBoleta.CANCELADA);

        assertEquals(50, p.getStock());
        assertEquals(EstadoBoleta.CANCELADA, b.getEstado());
    }

    @Test
    void noSePuedeCambiarUnaBoletaEntregada() {
        Boleta b = new Boleta();
        b.setEstado(EstadoBoleta.ENTREGADA);
        when(boletaRepository.findById(7L)).thenReturn(Optional.of(b));

        assertThrows(ReglaNegocioException.class, () -> service.cambiarEstado(7L, EstadoBoleta.CANCELADA));
    }
}
