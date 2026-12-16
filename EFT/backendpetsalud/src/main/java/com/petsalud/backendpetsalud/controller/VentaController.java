package com.petsalud.backendpetsalud.controller;

import com.petsalud.backendpetsalud.dto.ErrorResponse;
import com.petsalud.backendpetsalud.entity.Venta;
import com.petsalud.backendpetsalud.hateoas.VentaModelAssembler;
import com.petsalud.backendpetsalud.service.VentaService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.hateoas.CollectionModel;
import org.springframework.hateoas.EntityModel;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.methodOn;

@RestController
@RequestMapping("/api/ventas")
@Tag(name = "Ventas y Transacciones", description = "Procesamiento transaccional de ventas, control de stock, fidelización y HATEOAS")
public class VentaController {

    @Autowired
    private VentaService ventaService;

    @Autowired
    private VentaModelAssembler assembler;

    @PostMapping
    @Operation(summary = "Realizar venta", description = "Registra una venta atómica, descuenta inventario y acredita puntos de recompensa al cliente.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Venta procesada exitosamente"),
            @ApiResponse(responseCode = "400", description = "Carrito vacío o stock insuficiente", content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "404", description = "Usuario o productos no encontrados", content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    public ResponseEntity<EntityModel<Venta>> realizarVenta(
            @Parameter(description = "ID del cliente comprador", example = "1") @RequestParam Long usuarioId,
            @RequestBody List<Long> productosIds) {
        Venta nuevaVenta = ventaService.realizarVenta(usuarioId, productosIds);
        return ResponseEntity.status(HttpStatus.CREATED).body(assembler.toModel(nuevaVenta));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Obtener venta por ID", description = "Consulta el detalle de una transacción con enlaces al historial y recompensas del cliente.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Venta encontrada"),
            @ApiResponse(responseCode = "404", description = "Venta no encontrada")
    })
    public ResponseEntity<EntityModel<Venta>> obtenerVentaPorId(@PathVariable Long id) {
        return ventaService.obtenerVentaPorId(id)
                .map(assembler::toModel)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/usuario/{usuarioId}")
    @Operation(summary = "Listar ventas por cliente", description = "Obtiene el historial de compras de un cliente.")
    @ApiResponse(responseCode = "200", description = "Compras del cliente listadas")
    public ResponseEntity<CollectionModel<EntityModel<Venta>>> listarVentasPorUsuario(@PathVariable Long usuarioId) {
        List<Venta> ventas = ventaService.listarVentasPorUsuario(usuarioId);
        return ResponseEntity.ok(assembler.toCollectionModel(ventas,
                linkTo(methodOn(VentaController.class).listarVentasPorUsuario(usuarioId)).withSelfRel()));
    }

    @GetMapping
    @Operation(summary = "Listar todas las ventas", description = "Reporte consolidado de ventas de Clínica PetSalud (acceso exclusivo ADMIN).")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Ventas consolidadas listadas"),
            @ApiResponse(responseCode = "403", description = "Acceso restringido a ADMIN", content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    public ResponseEntity<CollectionModel<EntityModel<Venta>>> listarTodasLasVentas() {
        List<Venta> ventas = ventaService.listarTodasLasVentas();
        return ResponseEntity.ok(assembler.toCollectionModel(ventas,
                linkTo(methodOn(VentaController.class).listarTodasLasVentas()).withSelfRel()));
    }
}
