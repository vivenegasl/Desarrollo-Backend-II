package com.petsalud.backendpetsalud.hateoas;

import com.petsalud.backendpetsalud.controller.NotificacionController;
import com.petsalud.backendpetsalud.controller.RecompensaController;
import com.petsalud.backendpetsalud.controller.VentaController;
import com.petsalud.backendpetsalud.entity.Recompensa;
import org.springframework.hateoas.CollectionModel;
import org.springframework.hateoas.EntityModel;
import org.springframework.hateoas.Link;
import org.springframework.hateoas.server.RepresentationModelAssembler;
import org.springframework.stereotype.Component;

import java.util.List;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.methodOn;

@Component
public class RecompensaModelAssembler implements RepresentationModelAssembler<Recompensa, EntityModel<Recompensa>> {

    @Override
    public EntityModel<Recompensa> toModel(Recompensa recompensa) {
        EntityModel<Recompensa> model = EntityModel.of(recompensa,
                linkTo(methodOn(RecompensaController.class).obtenerRecompensaPorId(recompensa.getId())).withSelfRel(),
                linkTo(methodOn(RecompensaController.class).listarTodasLasRecompensas()).withRel("recompensas")
        );

        if (recompensa.getUsuario() != null && recompensa.getUsuario().getId() != null) {
            Long usuarioId = recompensa.getUsuario().getId();
            model.add(linkTo(methodOn(RecompensaController.class).listarRecompensasPorUsuario(usuarioId)).withRel("recompensas-usuario"));
            model.add(linkTo(methodOn(VentaController.class).listarVentasPorUsuario(usuarioId)).withRel("ventas-usuario"));
            model.add(linkTo(methodOn(NotificacionController.class).listarNotificacionesPorUsuario(usuarioId)).withRel("notificaciones-usuario"));
        }

        return model;
    }

    public CollectionModel<EntityModel<Recompensa>> toCollectionModel(List<Recompensa> recompensas, Link selfLink) {
        List<EntityModel<Recompensa>> items = recompensas.stream().map(this::toModel).toList();
        return CollectionModel.of(items, selfLink);
    }
}
