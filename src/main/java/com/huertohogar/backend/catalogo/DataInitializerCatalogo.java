package com.huertohogar.backend.catalogo;
import com.huertohogar.backend.catalogo.categoria.Categoria;
import com.huertohogar.backend.catalogo.categoria.CategoriaRepository;
import com.huertohogar.backend.catalogo.producto.Producto;
import com.huertohogar.backend.catalogo.producto.ProductoRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import java.math.BigDecimal;
@Component
public class DataInitializerCatalogo implements CommandLineRunner {
    private final CategoriaRepository categoriaRepository;
    private final ProductoRepository productoRepository;
    public DataInitializerCatalogo(CategoriaRepository categoriaRepository, ProductoRepository productoRepository) {
        this.categoriaRepository = categoriaRepository;
        this.productoRepository = productoRepository;
    }
    @Override
    public void run(String... args) {
        if (categoriaRepository.count() > 0) return;
        Categoria frutas = categoriaRepository.save(new Categoria("Frutas Frescas"));
        Categoria verduras = categoriaRepository.save(new Categoria("Verduras Orgánicas"));
        Categoria organicos = categoriaRepository.save(new Categoria("Productos Orgánicos"));
        Categoria lacteos = categoriaRepository.save(new Categoria("Productos Lácteos"));
        productoRepository.save(producto("FR001", "Manzanas Fuji", "Manzanas Fuji crujientes y dulces, cultivadas en el Valle del Maule.", 1200, "kilo", 150, 20, "/img/manzana.jpg", frutas));
        productoRepository.save(producto("FR002", "Naranjas Valencia", "Jugosas y ricas en vitamina C, ideales para zumos frescos y refrescantes.", 1000, "kilo", 80, 20, "/img/naranja.jpg", frutas));
        productoRepository.save(producto("FR003", "Plátanos Cavendish", "Plátanos maduros, dulces y cremosos, ricos en potasio.", 1100, "kilo", 60, 15, "/img/platano.jpg", frutas));
        productoRepository.save(producto("VR001", "Zanahorias Orgánicas", "Zanahorias crujientes cultivadas sin pesticidas en la Región de O'Higgins.", 900, "kilo", 15, 20, "/img/zanahoria.jpg", verduras));
        productoRepository.save(producto("VR002", "Espinacas Frescas", "Hojas seleccionadas de espinaca, ricas en hierro y nutrientes.", 850, "atado", 40, 10, "/img/espinaca.jpg", verduras));
        productoRepository.save(producto("VR003", "Pimientos Tricolores", "Pimientos rojos, verdes y amarillos frescos de cultivo hidropónico.", 1500, "malla 3 un", 25, 10, "/img/pimientos.jpg", verduras));
        productoRepository.save(producto("PO001", "Miel Orgánica", "Miel pura y orgánica producida por apicultores locales.", 5000, "frasco 500g", 30, 5, "/img/miel.jpg", organicos));
        productoRepository.save(producto("PO003", "Quinua Orgánica", "Grano ancestral andino rico en proteínas, libre de gluten.", 3200, "bolsa 500g", 45, 10, "/img/quinua.jpg", organicos));
        productoRepository.save(producto("PL001", "Leche Entera", "Leche fresca de libre pastoreo, pasteurizada en origen.", 1100, "litro", 50, 10, "/img/leche.jpg", lacteos));
    }
    private Producto producto(String codigo, String nombre, String descripcion, int precio, String unidad,
                              int stock, int stockCritico, String imagen, Categoria categoria) {
        Producto p = new Producto();
        p.setCodigo(codigo);
        p.setNombre(nombre);
        p.setDescripcion(descripcion);
        p.setPrecio(BigDecimal.valueOf(precio));
        p.setUnidad(unidad);
        p.setStock(stock);
        p.setStockCritico(stockCritico);
        p.setImagenUrl(imagen);
        p.setCategoria(categoria);
        return p;
    }
}
