package com.petsalud.backendpetsalud.hateoas;

import com.petsalud.backendpetsalud.controller.CitaController;
import com.petsalud.backendpetsalud.controller.ExpedienteMedicoController;
import com.petsalud.backendpetsalud.controller.MascotaController;
import com.petsalud.backendpetsalud.entity.Mascota;
import org.springframework.hateoas.CollectionModel;
import org.springframework.hateoas.EntityModel;
import org.springframework.hateoas.Link;
import org.springframework.hateoas.server.RepresentationModelAssembler;
import org.springframework.stereotype.Component;

import java.util.List;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.methodOn;

@Component
public class MascotaModelAssembler implements RepresentationModelAssembler<Mascota, EntityModel<Mascota>> {

    @Override
    public EntityModel<Mascota> toModel(Mascota mascota) {
        EntityModel<Mascota> model = EntityModel.of(mascota,
                linkTo(methodOn(MascotaController.class).obtenerMascotaPorId(mascota.getId())).withSelfRel(),
                linkTo(methodOn(MascotaController.class).listarTodasLasMascotas()).withRel("mascotas"),
                linkTo(methodOn(CitaController.class).listarCitasPorMascota(mascota.getId())).withRel("citas"),
                linkTo(methodOn(ExpedienteMedicoController.class).listarRegistrosPorMascota(mascota.getId())).withRel("expedientes-medicos")
        );

        if (mascota.getPropietario() != null && mascota.getPropietario().getId() != null) {
            model.add(linkTo(methodOn(MascotaController.class).listarMascotasPorPropietario(mascota.getPropietario().getId()))
                    .withRel("mascotas-propietario"));
        }

        return model;
    }

    public CollectionModel<EntityModel<Mascota>> toCollectionModel(List<Mascota> mascotas, Link selfLink) {
        List<EntityModel<Mascota>> items = mascotas.stream().map(this::toModel).toList();
        return CollectionModel.of(items, selfLink);
    }
}
