package com.petsalud.backendpetsalud.controller;

import com.petsalud.backendpetsalud.dto.ErrorResponse;
import com.petsalud.backendpetsalud.entity.ExpedienteMedico;
import com.petsalud.backendpetsalud.hateoas.ExpedienteMedicoModelAssembler;
import com.petsalud.backendpetsalud.service.ExpedienteMedicoService;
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
@RequestMapping("/api/expedientes")
@Tag(name = "Expedientes Médicos", description = "Gestión confidencial de fichas clínicas veterinarias (Acceso restringido: VETERINARIO / ADMIN)")
public class ExpedienteMedicoController {

    @Autowired
    private ExpedienteMedicoService expedienteMedicoService;

    @Autowired
    private ExpedienteMedicoModelAssembler assembler;

    @PostMapping
    @Operation(summary = "Crear registro clínico", description = "Registra un nuevo diagnóstico y tratamiento validando campos obligatorios y rol VETERINARIO.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Expediente médico registrado"),
            @ApiResponse(responseCode = "400", description = "Campos clínicos incompletos o usuario no veterinario", content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "403", description = "Acceso denegado por rol", content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    public ResponseEntity<EntityModel<ExpedienteMedico>> agregarRegistro(
            @Parameter(description = "ID de la mascota", example = "1") @RequestParam Long mascotaId,
            @Parameter(description = "ID del veterinario", example = "2") @RequestParam Long veterinarioId,
            @RequestBody ExpedienteMedico registro) {
        ExpedienteMedico nuevoRegistro = expedienteMedicoService.agregarRegistro(mascotaId, veterinarioId, registro);
        return ResponseEntity.status(HttpStatus.CREATED).body(assembler.toModel(nuevoRegistro));
    }

    @GetMapping
    @Operation(summary = "Listar todos los expedientes médicos", description = "Retorna el catálogo completo de fichas clínicas con enlaces HATEOAS.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Listado obtenido"),
            @ApiResponse(responseCode = "403", description = "Acceso restringido a VETERINARIO o ADMIN", content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    public ResponseEntity<CollectionModel<EntityModel<ExpedienteMedico>>> listarTodosLosExpedientes() {
        List<ExpedienteMedico> registros = expedienteMedicoService.listarTodosLosExpedientes();
        return ResponseEntity.ok(assembler.toCollectionModel(registros,
                linkTo(methodOn(ExpedienteMedicoController.class).listarTodosLosExpedientes()).withSelfRel()));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Obtener expediente por ID", description = "Consulta una ficha médica específica con enlaces hacia la mascota y sus citas.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Expediente encontrado"),
            @ApiResponse(responseCode = "404", description = "Expediente no encontrado")
    })
    public ResponseEntity<EntityModel<ExpedienteMedico>> obtenerRegistroPorId(@PathVariable Long id) {
        return expedienteMedicoService.obtenerRegistroPorId(id)
                .map(assembler::toModel)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/mascota/{mascotaId}")
    @Operation(summary = "Listar historial médico por mascota", description = "Obtiene todos los registros clínicos de una mascota.")
    @ApiResponse(responseCode = "200", description = "Historial obtenido")
    public ResponseEntity<CollectionModel<EntityModel<ExpedienteMedico>>> listarRegistrosPorMascota(@PathVariable Long mascotaId) {
        List<ExpedienteMedico> registros = expedienteMedicoService.listarRegistrosPorMascota(mascotaId);
        return ResponseEntity.ok(assembler.toCollectionModel(registros,
                linkTo(methodOn(ExpedienteMedicoController.class).listarRegistrosPorMascota(mascotaId)).withSelfRel()));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Eliminar expediente médico", description = "Operación administrativa exclusiva del rol ADMIN.")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Expediente eliminado"),
            @ApiResponse(responseCode = "403", description = "Acceso restringido a ADMIN", content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    public ResponseEntity<Void> eliminarRegistro(@PathVariable Long id) {
        expedienteMedicoService.eliminarRegistro(id);
        return ResponseEntity.noContent().build();
    }
}
