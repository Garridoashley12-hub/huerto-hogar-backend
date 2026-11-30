package com.huertohogar.backend.catalogo.categoria;
import com.huertohogar.backend.catalogo.categoria.dto.CategoriaRequest;
import com.huertohogar.backend.catalogo.categoria.dto.CategoriaResponse;
import com.huertohogar.backend.catalogo.producto.ProductoRepository;
import com.huertohogar.backend.common.RecursoNoEncontradoException;
import com.huertohogar.backend.common.ReglaNegocioException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
@Service
public class CategoriaService {
    private final CategoriaRepository categoriaRepository;
    private final ProductoRepository productoRepository;
    public CategoriaService(CategoriaRepository categoriaRepository, ProductoRepository productoRepository) {
        this.categoriaRepository = categoriaRepository;
        this.productoRepository = productoRepository;
    }
    @Transactional(readOnly = true)
    public List<CategoriaResponse> listar() {
        return categoriaRepository.findAll().stream().map(this::aResponse).toList();
    }
    @Transactional(readOnly = true)
    public CategoriaResponse obtener(Long id) {
        return aResponse(buscar(id));
    }
    @Transactional
    public CategoriaResponse crear(CategoriaRequest req) {
        if (categoriaRepository.existsByNombreIgnoreCase(req.nombre())) {
            throw new ReglaNegocioException("Ya existe una categoría con ese nombre");
        }
        return aResponse(categoriaRepository.save(new Categoria(req.nombre().trim())));
    }
    @Transactional
    public CategoriaResponse actualizar(Long id, CategoriaRequest req) {
        Categoria categoria = buscar(id);
        categoria.setNombre(req.nombre().trim());
        return aResponse(categoria);
    }
    @Transactional
    public void eliminar(Long id) {
        Categoria categoria = buscar(id);
        if (productoRepository.existsByCategoriaId(id)) {
            throw new ReglaNegocioException("No se puede eliminar: la categoría tiene productos asociados");
        }
        categoriaRepository.delete(categoria);
    }
    private Categoria buscar(Long id) {
        return categoriaRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Categoría no encontrada: " + id));
    }
    private CategoriaResponse aResponse(Categoria c) {
        return new CategoriaResponse(c.getId(), c.getNombre());
    }
}
