package com.petsalud.backendpetsalud.hateoas;

import com.petsalud.backendpetsalud.controller.CitaController;
import com.petsalud.backendpetsalud.controller.ExpedienteMedicoController;
import com.petsalud.backendpetsalud.controller.MascotaController;
import com.petsalud.backendpetsalud.entity.Cita;
import org.springframework.hateoas.CollectionModel;
import org.springframework.hateoas.EntityModel;
import org.springframework.hateoas.server.RepresentationModelAssembler;
import org.springframework.stereotype.Component;

import java.util.List;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.methodOn;

@Component
public class CitaModelAssembler implements RepresentationModelAssembler<Cita, EntityModel<Cita>> {

    @Override
    public EntityModel<Cita> toModel(Cita cita) {
        EntityModel<Cita> model = EntityModel.of(cita,
                linkTo(methodOn(CitaController.class).obtenerCitaPorId(cita.getId())).withSelfRel(),
                linkTo(methodOn(CitaController.class).listarTodasLasCitas()).withRel("citas")
        );

        if (cita.getMascota() != null && cita.getMascota().getId() != null) {
            Long mascotaId = cita.getMascota().getId();
            model.add(linkTo(methodOn(MascotaController.class).obtenerMascotaPorId(mascotaId)).withRel("mascota"));
            model.add(linkTo(methodOn(ExpedienteMedicoController.class).listarRegistrosPorMascota(mascotaId)).withRel("expedientes-mascota"));
        }

        if (cita.getVeterinario() != null && cita.getVeterinario().getId() != null) {
            model.add(linkTo(methodOn(CitaController.class).listarCitasPorVeterinario(cita.getVeterinario().getId())).withRel("agenda-veterinario"));
        }

        if (!"Cancelada".equalsIgnoreCase(cita.getEstado())) {
            model.add(linkTo(methodOn(CitaController.class).cancelarCita(cita.getId())).withRel("cancelar"));
            model.add(linkTo(methodOn(CitaController.class).actualizarEstadoCita(cita.getId(), "Completada")).withRel("completar"));
        }

        return model;
    }

    public CollectionModel<EntityModel<Cita>> toCollectionModel(List<Cita> citas, org.springframework.hateoas.Link selfLink) {
        List<EntityModel<Cita>> items = citas.stream().map(this::toModel).toList();
        return CollectionModel.of(items, selfLink);
    }
}
