package com.petsalud.backendpetsalud.controller;

import com.petsalud.backendpetsalud.dto.ErrorResponse;
import com.petsalud.backendpetsalud.entity.Recompensa;
import com.petsalud.backendpetsalud.hateoas.RecompensaModelAssembler;
import com.petsalud.backendpetsalud.service.RecompensaService;
import io.swagger.v3.oas.annotations.Operation;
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
@RequestMapping("/api/recompensas")
@Tag(name = "Programa de Recompensas", description = "Gestión de puntos acumulados, beneficios de fidelización y enlaces HATEOAS")
public class RecompensaController {

    @Autowired
    private RecompensaService recompensaService;

    @Autowired
    private RecompensaModelAssembler assembler;

    @PostMapping("/usuario/{usuarioId}")
    @Operation(summary = "Asignar recompensa a usuario", description = "Acredita puntos positivos al perfil de fidelización del cliente.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Recompensa agregada"),
            @ApiResponse(responseCode = "400", description = "Cantidad de puntos inválida", content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "404", description = "Usuario no encontrado", content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    public ResponseEntity<EntityModel<Recompensa>> agregarRecompensa(@PathVariable Long usuarioId, @RequestBody Recompensa recompensa) {
        Recompensa nuevaRecompensa = recompensaService.agregarRecompensa(usuarioId, recompensa);
        return ResponseEntity.status(HttpStatus.CREATED).body(assembler.toModel(nuevaRecompensa));
    }

    @GetMapping
    @Operation(summary = "Listar todas las recompensas", description = "Obtiene el registro global de puntos acumulados.")
    @ApiResponse(responseCode = "200", description = "Recompensas listadas")
    public ResponseEntity<CollectionModel<EntityModel<Recompensa>>> listarTodasLasRecompensas() {
        List<Recompensa> recompensas = recompensaService.listarTodasLasRecompensas();
        return ResponseEntity.ok(assembler.toCollectionModel(recompensas,
                linkTo(methodOn(RecompensaController.class).listarTodasLasRecompensas()).withSelfRel()));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Obtener recompensa por ID", description = "Consulta un movimiento de puntos específico.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Recompensa encontrada"),
            @ApiResponse(responseCode = "404", description = "Recompensa no encontrada")
    })
    public ResponseEntity<EntityModel<Recompensa>> obtenerRecompensaPorId(@PathVariable Long id) {
        return recompensaService.obtenerRecompensaPorId(id)
                .map(assembler::toModel)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/usuario/{usuarioId}")
    @Operation(summary = "Listar recompensas por usuario", description = "Consulta el historial de puntos acumulados por un cliente.")
    @ApiResponse(responseCode = "200", description = "Recompensas del usuario listadas")
    public ResponseEntity<CollectionModel<EntityModel<Recompensa>>> listarRecompensasPorUsuario(@PathVariable Long usuarioId) {
        List<Recompensa> recompensas = recompensaService.listarRecompensasPorUsuario(usuarioId);
        return ResponseEntity.ok(assembler.toCollectionModel(recompensas,
                linkTo(methodOn(RecompensaController.class).listarRecompensasPorUsuario(usuarioId)).withSelfRel()));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Eliminar recompensa", description = "Elimina un registro de puntos (solo ADMIN).")
    @ApiResponse(responseCode = "204", description = "Recompensa eliminada")
    public ResponseEntity<Void> eliminarRecompensa(@PathVariable Long id) {
        recompensaService.eliminarRecompensa(id);
        return ResponseEntity.noContent().build();
    }
}
