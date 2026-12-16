package com.petsalud.backendpetsalud.controller;

import com.petsalud.backendpetsalud.dto.ErrorResponse;
import com.petsalud.backendpetsalud.entity.Mascota;
import com.petsalud.backendpetsalud.hateoas.MascotaModelAssembler;
import com.petsalud.backendpetsalud.service.MascotaService;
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
@RequestMapping("/api/mascotas")
@Tag(name = "Mascotas", description = "Administración de perfiles de mascotas y relación con propietarios, citas y expedientes")
public class MascotaController {

    @Autowired
    private MascotaService mascotaService;

    @Autowired
    private MascotaModelAssembler assembler;

    @PostMapping("/propietario/{propietarioId}")
    @Operation(summary = "Registrar mascota", description = "Asocia una nueva mascota a un propietario existente.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Mascota registrada"),
            @ApiResponse(responseCode = "400", description = "Datos obligatorios faltantes", content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "404", description = "Propietario no encontrado", content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    public ResponseEntity<EntityModel<Mascota>> registrarMascota(@PathVariable Long propietarioId, @RequestBody Mascota mascota) {
        Mascota nuevaMascota = mascotaService.registrarMascota(mascota, propietarioId);
        return ResponseEntity.status(HttpStatus.CREATED).body(assembler.toModel(nuevaMascota));
    }

    @GetMapping
    @Operation(summary = "Listar todas las mascotas", description = "Retorna todas las mascotas registradas con enlaces HATEOAS a citas y expedientes.")
    @ApiResponse(responseCode = "200", description = "Listado obtenido")
    public ResponseEntity<CollectionModel<EntityModel<Mascota>>> listarTodasLasMascotas() {
        List<Mascota> mascotas = mascotaService.listarTodasLasMascotas();
        return ResponseEntity.ok(assembler.toCollectionModel(mascotas,
                linkTo(methodOn(MascotaController.class).listarTodasLasMascotas()).withSelfRel()));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Obtener mascota por ID", description = "Consulta el perfil de una mascota específica.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Mascota encontrada"),
            @ApiResponse(responseCode = "404", description = "Mascota no encontrada")
    })
    public ResponseEntity<EntityModel<Mascota>> obtenerMascotaPorId(@PathVariable Long id) {
        return mascotaService.obtenerMascotaPorId(id)
                .map(assembler::toModel)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PutMapping("/{id}")
    @Operation(summary = "Actualizar mascota", description = "Modifica los datos clínicos o identificatorios de una mascota.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Mascota actualizada"),
            @ApiResponse(responseCode = "404", description = "Mascota no encontrada", content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    public ResponseEntity<EntityModel<Mascota>> actualizarMascota(@PathVariable Long id, @RequestBody Mascota mascota) {
        Mascota mascotaActualizada = mascotaService.actualizarMascota(id, mascota);
        return ResponseEntity.ok(assembler.toModel(mascotaActualizada));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Eliminar mascota", description = "Elimina el registro de una mascota por su ID.")
    @ApiResponse(responseCode = "204", description = "Mascota eliminada")
    public ResponseEntity<Void> eliminarMascota(@PathVariable Long id) {
        mascotaService.eliminarMascota(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/propietario/{propietarioId}")
    @Operation(summary = "Listar mascotas por propietario", description = "Obtiene todas las mascotas pertenecientes a un dueño.")
    @ApiResponse(responseCode = "200", description = "Mascotas del propietario listadas")
    public ResponseEntity<CollectionModel<EntityModel<Mascota>>> listarMascotasPorPropietario(@PathVariable Long propietarioId) {
        List<Mascota> mascotas = mascotaService.listarMascotasPorPropietario(propietarioId);
        return ResponseEntity.ok(assembler.toCollectionModel(mascotas,
                linkTo(methodOn(MascotaController.class).listarMascotasPorPropietario(propietarioId)).withSelfRel()));
    }
}
