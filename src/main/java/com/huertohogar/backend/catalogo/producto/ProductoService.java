package com.huertohogar.backend.catalogo.producto;
import com.huertohogar.backend.catalogo.categoria.Categoria;
import com.huertohogar.backend.catalogo.categoria.CategoriaRepository;
import com.huertohogar.backend.catalogo.producto.dto.ProductoRequest;
import com.huertohogar.backend.catalogo.producto.dto.ProductoResponse;
import com.huertohogar.backend.common.RecursoNoEncontradoException;
import com.huertohogar.backend.common.ReglaNegocioException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
@Service
public class ProductoService {
    private final ProductoRepository productoRepository;
    private final CategoriaRepository categoriaRepository;
    public ProductoService(ProductoRepository productoRepository, CategoriaRepository categoriaRepository) {
        this.productoRepository = productoRepository;
        this.categoriaRepository = categoriaRepository;
    }
    @Transactional(readOnly = true)
    public List<ProductoResponse> listar() {
        return productoRepository.findAll().stream().map(this::aResponse).toList();
    }
    @Transactional(readOnly = true)
    public ProductoResponse obtener(Long id) {
        return aResponse(buscar(id));
    }
    @Transactional
    public ProductoResponse crear(ProductoRequest req) {
        if (productoRepository.existsByCodigo(req.codigo())) {
            throw new ReglaNegocioException("Ya existe un producto con el código " + req.codigo());
        }
        Producto producto = new Producto();
        aplicar(producto, req);
        return aResponse(productoRepository.save(producto));
    }
    @Transactional
    public ProductoResponse actualizar(Long id, ProductoRequest req) {
        Producto producto = buscar(id);
        if (!producto.getCodigo().equals(req.codigo()) && productoRepository.existsByCodigo(req.codigo())) {
            throw new ReglaNegocioException("Ya existe un producto con el código " + req.codigo());
        }
        aplicar(producto, req);
        return aResponse(producto);
    }
    @Transactional
    public void eliminar(Long id) {
        productoRepository.delete(buscar(id));
    }
    private void aplicar(Producto p, ProductoRequest req) {
        Categoria categoria = categoriaRepository.findById(req.categoriaId())
                .orElseThrow(() -> new RecursoNoEncontradoException("Categoría no encontrada: " + req.categoriaId()));
        p.setCodigo(req.codigo().trim());
        p.setNombre(req.nombre().trim());
        p.setDescripcion(req.descripcion());
        p.setPrecio(req.precio());
        p.setUnidad(req.unidad());
        p.setStock(req.stock());
        p.setStockCritico(req.stockCritico());
        p.setImagenUrl(req.imagenUrl());
        p.setCategoria(categoria);
    }
    private Producto buscar(Long id) {
        return productoRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Producto no encontrado: " + id));
    }
    private ProductoResponse aResponse(Producto p) {
        return new ProductoResponse(
                p.getId(), p.getCodigo(), p.getNombre(), p.getDescripcion(), p.getPrecio(),
                p.getUnidad(), p.getStock(), p.getStockCritico(),
                p.getStock() < p.getStockCritico(),
                p.getImagenUrl(),
                p.getCategoria().getId(), p.getCategoria().getNombre());
    }
}
