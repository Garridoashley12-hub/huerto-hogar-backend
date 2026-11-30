package com.huertohogar.backend.boletas;

import com.huertohogar.backend.boletas.dto.BoletaResponse;
import com.huertohogar.backend.boletas.dto.CrearBoletaRequest;
import com.huertohogar.backend.boletas.dto.EstadoRequest;
import com.huertohogar.backend.security.UsuarioAutenticado;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/boletas")
@Tag(name = "Boletas", description = "Compras, boletas y estados")
public class BoletaController {

    private final BoletaService service;

    public BoletaController(BoletaService service) {
        this.service = service;
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMINISTRADOR','VENDEDOR')")
    @Operation(summary = "Listar todas las boletas", description = "ADMINISTRADOR y VENDEDOR")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "OK"),
            @ApiResponse(responseCode = "401", description = "Sin token"),
            @ApiResponse(responseCode = "403", description = "Rol insuficiente")
    })
    public List<BoletaResponse> listar() {
        return service.listarTodas();
    }

    @GetMapping("/mias")
    @PreAuthorize("hasRole('CLIENTE')")
    @Operation(summary = "Mis boletas", description = "Solo CLIENTE")
    public List<BoletaResponse> mias(@AuthenticationPrincipal UsuarioAutenticado yo) {
        return service.listarMias(yo.id());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Detalle de boleta", description = "ADMINISTRADOR, VENDEDOR o el cliente dueño")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "OK"),
            @ApiResponse(responseCode = "403", description = "Es de otro cliente"),
            @ApiResponse(responseCode = "404", description = "No encontrada")
    })
    public BoletaResponse obtener(@PathVariable Long id, @AuthenticationPrincipal UsuarioAutenticado yo) {
        return service.obtener(id, yo);
    }

    @PostMapping
    @PreAuthorize("hasRole('CLIENTE')")
    @Operation(summary = "Crear boleta desde el carrito",
            description = "Solo CLIENTE. El backend calcula precios y descuenta stock")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Boleta creada"),
            @ApiResponse(responseCode = "400", description = "Datos inválidos"),
            @ApiResponse(responseCode = "404", description = "Producto no encontrado"),
            @ApiResponse(responseCode = "409", description = "Stock insuficiente")
    })
    public ResponseEntity<BoletaResponse> crear(@AuthenticationPrincipal UsuarioAutenticado yo,
                                                @Valid @RequestBody CrearBoletaRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.crear(yo.id(), req));
    }

    @PutMapping("/{id}/estado")
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    @Operation(summary = "Cambiar estado",
            description = "Solo ADMINISTRADOR. PENDIENTE→EN_PREPARACION/CANCELADA; EN_PREPARACION→ENTREGADA/CANCELADA")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "OK"),
            @ApiResponse(responseCode = "409", description = "Transición no permitida")
    })
    public BoletaResponse cambiarEstado(@PathVariable Long id, @Valid @RequestBody EstadoRequest req) {
        return service.cambiarEstado(id, req.estado());
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    @Operation(summary = "Eliminar boleta",
            description = "Solo ADMINISTRADOR. Restaura stock si no estaba entregada ni cancelada")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        service.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}
