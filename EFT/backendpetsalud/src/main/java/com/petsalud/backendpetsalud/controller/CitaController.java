package com.petsalud.backendpetsalud.controller;

import com.petsalud.backendpetsalud.dto.ErrorResponse;
import com.petsalud.backendpetsalud.entity.Cita;
import com.petsalud.backendpetsalud.hateoas.CitaModelAssembler;
import com.petsalud.backendpetsalud.service.CitaService;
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

import java.time.LocalDateTime;
import java.util.List;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.methodOn;

@RestController
@RequestMapping("/api/citas")
@Tag(name = "Citas Veterinarias", description = "Gestión de agendamiento, estados, horarios veterinarios y enlaces HATEOAS de citas")
public class CitaController {

    @Autowired
    private CitaService citaService;

    @Autowired
    private CitaModelAssembler citaModelAssembler;

    @PostMapping
    @Operation(summary = "Agendar nueva cita veterinaria", description = "Programa una cita validando existencia de mascota, rol VETERINARIO y disponibilidad de horario.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Cita agendada exitosamente con enlaces HATEOAS"),
            @ApiResponse(responseCode = "400", description = "Datos inválidos o usuario sin rol VETERINARIO", content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "404", description = "Mascota o veterinario no encontrado", content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "409", description = "Conflicto de horario: veterinario ocupado", content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    public ResponseEntity<EntityModel<Cita>> agendarCita(
            @Parameter(description = "ID de la mascota", example = "1") @RequestParam Long mascotaId,
            @Parameter(description = "ID del veterinario", example = "2") @RequestParam Long veterinarioId,
            @Parameter(description = "Fecha y hora ISO-8601", example = "2026-12-20T11:00:00") @RequestParam String fechaHora,
            @Parameter(description = "Motivo clínico de la atención", example = "Vacunación anual") @RequestParam String motivo) {
        LocalDateTime fechaHoraParsed = LocalDateTime.parse(fechaHora);
        Cita nuevaCita = citaService.agendarCita(mascotaId, veterinarioId, fechaHoraParsed, motivo);
        return ResponseEntity.status(HttpStatus.CREATED).body(citaModelAssembler.toModel(nuevaCita));
    }

    @GetMapping
    @Operation(summary = "Listar todas las citas", description = "Retorna la colección completa de citas con enlaces HATEOAS por recurso.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Listado obtenido correctamente"),
            @ApiResponse(responseCode = "401", description = "No autenticado", content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    public ResponseEntity<CollectionModel<EntityModel<Cita>>> listarTodasLasCitas() {
        List<Cita> citas = citaService.listarTodasLasCitas();
        return ResponseEntity.ok(citaModelAssembler.toCollectionModel(citas,
                linkTo(methodOn(CitaController.class).listarTodasLasCitas()).withSelfRel()));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Obtener cita por ID", description = "Consulta el detalle de una cita específica e incluye enlaces a mascota, agenda y acciones.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Cita encontrada"),
            @ApiResponse(responseCode = "404", description = "Cita no encontrada")
    })
    public ResponseEntity<EntityModel<Cita>> obtenerCitaPorId(@PathVariable Long id) {
        return citaService.obtenerCitaPorId(id)
                .map(citaModelAssembler::toModel)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PutMapping("/{id}/estado")
    @Operation(summary = "Actualizar estado de cita", description = "Actualiza el estado dentro de la máquina permitida (Agendada, Completada, Cancelada).")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Estado actualizado correctamente"),
            @ApiResponse(responseCode = "400", description = "Estado inválido", content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "403", description = "Acceso restringido a VETERINARIO o ADMIN", content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "404", description = "Cita no encontrada", content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    public ResponseEntity<EntityModel<Cita>> actualizarEstadoCita(
            @PathVariable Long id,
            @Parameter(description = "Nuevo estado (Agendada, Completada, Cancelada)", example = "Completada") @RequestParam String estado) {
        Cita citaActualizada = citaService.actualizarEstadoCita(id, estado);
        return ResponseEntity.ok(citaModelAssembler.toModel(citaActualizada));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Cancelar cita (borrado lógico)", description = "Cambia el estado de la cita a Cancelada preservando la trazabilidad histórica.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Cita cancelada conservando su registro"),
            @ApiResponse(responseCode = "404", description = "Cita no encontrada", content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    public ResponseEntity<EntityModel<Cita>> cancelarCita(@PathVariable Long id) {
        Cita cancelada = citaService.cancelarCita(id);
        return ResponseEntity.ok(citaModelAssembler.toModel(cancelada));
    }

    @GetMapping("/mascota/{mascotaId}")
    @Operation(summary = "Listar citas por mascota", description = "Obtiene las citas asociadas a una mascota específica.")
    @ApiResponse(responseCode = "200", description = "Citas de la mascota listadas")
    public ResponseEntity<CollectionModel<EntityModel<Cita>>> listarCitasPorMascota(@PathVariable Long mascotaId) {
        List<Cita> citas = citaService.listarCitasPorMascota(mascotaId);
        return ResponseEntity.ok(citaModelAssembler.toCollectionModel(citas,
                linkTo(methodOn(CitaController.class).listarCitasPorMascota(mascotaId)).withSelfRel()));
    }

    @GetMapping("/veterinario/{veterinarioId}")
    @Operation(summary = "Listar citas por veterinario", description = "Consulta la agenda de citas asignadas a un médico veterinario.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Agenda obtenida"),
            @ApiResponse(responseCode = "403", description = "Acceso restringido a VETERINARIO o ADMIN", content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    public ResponseEntity<CollectionModel<EntityModel<Cita>>> listarCitasPorVeterinario(@PathVariable Long veterinarioId) {
        List<Cita> citas = citaService.listarCitasPorVeterinario(veterinarioId);
        return ResponseEntity.ok(citaModelAssembler.toCollectionModel(citas,
                linkTo(methodOn(CitaController.class).listarCitasPorVeterinario(veterinarioId)).withSelfRel()));
    }

    @GetMapping("/entre-fechas")
    @Operation(summary = "Listar citas en rango de fechas", description = "Filtra citas programadas entre dos marcas temporales ISO-8601.")
    @ApiResponse(responseCode = "200", description = "Citas filtradas por rango")
    public ResponseEntity<CollectionModel<EntityModel<Cita>>> listarCitasEntreFechas(
            @Parameter(description = "Inicio ISO-8601", example = "2026-12-01T00:00:00") @RequestParam String inicio,
            @Parameter(description = "Fin ISO-8601", example = "2026-12-31T23:59:59") @RequestParam String fin) {
        LocalDateTime inicioParsed = LocalDateTime.parse(inicio);
        LocalDateTime finParsed = LocalDateTime.parse(fin);
        List<Cita> citas = citaService.listarCitasEntreFechas(inicioParsed, finParsed);
        return ResponseEntity.ok(citaModelAssembler.toCollectionModel(citas,
                linkTo(methodOn(CitaController.class).listarCitasEntreFechas(inicio, fin)).withSelfRel()));
    }
}
