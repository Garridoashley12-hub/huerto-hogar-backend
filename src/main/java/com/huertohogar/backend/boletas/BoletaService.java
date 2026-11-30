package com.huertohogar.backend.boletas;

import com.huertohogar.backend.boletas.dto.BoletaResponse;
import com.huertohogar.backend.boletas.dto.CrearBoletaRequest;
import com.huertohogar.backend.boletas.dto.ItemBoletaRequest;
import com.huertohogar.backend.catalogo.producto.Producto;
import com.huertohogar.backend.common.RecursoNoEncontradoException;
import com.huertohogar.backend.common.ReglaNegocioException;
import com.huertohogar.backend.security.UsuarioAutenticado;
import com.huertohogar.backend.usuarios.Rol;
import com.huertohogar.backend.usuarios.Usuario;
import com.huertohogar.backend.usuarios.UsuarioRepository;
import jakarta.persistence.EntityManager;
import jakarta.persistence.LockModeType;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.EnumSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Service
public class BoletaService {

    // Transiciones permitidas. Cualquier otro cambio es un error de negocio (409).
    private static final Map<EstadoBoleta, Set<EstadoBoleta>> TRANSICIONES = Map.of(
            EstadoBoleta.PENDIENTE, EnumSet.of(EstadoBoleta.EN_PREPARACION, EstadoBoleta.CANCELADA),
            EstadoBoleta.EN_PREPARACION, EnumSet.of(EstadoBoleta.ENTREGADA, EstadoBoleta.CANCELADA),
            EstadoBoleta.ENTREGADA, EnumSet.noneOf(EstadoBoleta.class),
            EstadoBoleta.CANCELADA, EnumSet.noneOf(EstadoBoleta.class));

    private final BoletaRepository boletaRepository;
    private final UsuarioRepository usuarioRepository;
    private final EntityManager em;

    public BoletaService(BoletaRepository boletaRepository, UsuarioRepository usuarioRepository, EntityManager em) {
        this.boletaRepository = boletaRepository;
        this.usuarioRepository = usuarioRepository;
        this.em = em;
    }

    /**
     * Crea una boleta desde el carrito.
     * Todo ocurre en una transacción: si algo falla, se revierte todo.
     */
    @Transactional
    public BoletaResponse crear(Long usuarioId, CrearBoletaRequest req) {
        Usuario usuario = usuarioRepository.findById(usuarioId)
                .orElseThrow(() -> new RecursoNoEncontradoException("Usuario no encontrado"));

        Map<Long, Integer> cantidades = consolidar(req.items());

        Boleta boleta = new Boleta();
        boleta.setUsuario(usuario);

        BigDecimal total = BigDecimal.ZERO;
        for (Map.Entry<Long, Integer> e : cantidades.entrySet()) {
            // B) Bloqueo pesimista: otra compra debe esperar a que esta termine
            Producto producto = em.find(Producto.class, e.getKey(), LockModeType.PESSIMISTIC_WRITE);
            if (producto == null) {
                throw new RecursoNoEncontradoException("Producto no encontrado: " + e.getKey());
            }
            int cantidad = e.getValue();

            // C) Validación de stock
            if (producto.getStock() < cantidad) {
                throw new ReglaNegocioException(
                        "Stock insuficiente para " + producto.getNombre() + ": disponible " + producto.getStock());
            }

            // D) Precio desde la BD. E) Descuento de stock.
            producto.setStock(producto.getStock() - cantidad);
            DetalleBoleta detalle = new DetalleBoleta(producto, cantidad, producto.getPrecio());
            boleta.agregarDetalle(detalle);

            // F) Total calculado en el servidor
            total = total.add(detalle.getSubtotal());
        }

        boleta.setTotal(total);
        // G) Guardar. Al salir del método, la transacción hace commit.
        return BoletaResponse.de(boletaRepository.save(boleta));
    }

    @Transactional(readOnly = true)
    public List<BoletaResponse> listarTodas() {
        return boletaRepository.findAllByOrderByFechaCreacionDesc().stream()
                .map(BoletaResponse::de).toList();
    }

    @Transactional(readOnly = true)
    public List<BoletaResponse> listarMias(Long usuarioId) {
        return boletaRepository.findByUsuarioIdOrderByFechaCreacionDesc(usuarioId).stream()
                .map(BoletaResponse::de).toList();
    }

    @Transactional(readOnly = true)
    public BoletaResponse obtener(Long id, UsuarioAutenticado yo) {
        Boleta b = buscar(id);
        boolean esPersonal = yo.rol() == Rol.ADMINISTRADOR || yo.rol() == Rol.VENDEDOR;
        boolean esDueno = b.getUsuario().getId().equals(yo.id());
        if (!esPersonal && !esDueno) {
            // Se convierte en 403 con el GlobalExceptionHandler del Integrante 1
            throw new AccessDeniedException("Esta boleta pertenece a otro cliente");
        }
        return BoletaResponse.de(b);
    }

    @Transactional
    public BoletaResponse cambiarEstado(Long id, EstadoBoleta nuevo) {
        Boleta b = buscar(id);
        EstadoBoleta actual = b.getEstado();

        if (!TRANSICIONES.get(actual).contains(nuevo)) {
            throw new ReglaNegocioException("No se puede pasar de " + actual + " a " + nuevo);
        }
        // Al cancelar, el stock vuelve al inventario
        if (nuevo == EstadoBoleta.CANCELADA) {
            restaurarStock(b);
        }
        b.setEstado(nuevo);
        return BoletaResponse.de(b);
    }

    @Transactional
    public void eliminar(Long id) {
        Boleta b = buscar(id);
        // Si todavía no se entregó ni se canceló, el stock vuelve a estar disponible
        if (b.getEstado() == EstadoBoleta.PENDIENTE || b.getEstado() == EstadoBoleta.EN_PREPARACION) {
            restaurarStock(b);
        }
        boletaRepository.delete(b);
    }

    // Suma cantidades de productos repetidos. LinkedHashMap conserva el orden.
    private Map<Long, Integer> consolidar(List<ItemBoletaRequest> items) {
        Map<Long, Integer> mapa = new LinkedHashMap<>();
        for (ItemBoletaRequest it : items) {
            mapa.merge(it.productoId(), it.cantidad(), Integer::sum);
        }
        return mapa;
    }

    private void restaurarStock(Boleta b) {
        for (DetalleBoleta d : b.getDetalles()) {
            Producto p = em.find(Producto.class, d.getProducto().getId(), LockModeType.PESSIMISTIC_WRITE);
            p.setStock(p.getStock() + d.getCantidad());
        }
    }

    private Boleta buscar(Long id) {
        return boletaRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Boleta no encontrada: " + id));
    }
}
