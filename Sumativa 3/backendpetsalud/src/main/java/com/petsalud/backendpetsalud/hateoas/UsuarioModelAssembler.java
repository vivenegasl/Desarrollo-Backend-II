package com.petsalud.backendpetsalud.hateoas;

import com.petsalud.backendpetsalud.controller.MascotaController;
import com.petsalud.backendpetsalud.controller.NotificacionController;
import com.petsalud.backendpetsalud.controller.RecompensaController;
import com.petsalud.backendpetsalud.controller.UsuarioController;
import com.petsalud.backendpetsalud.controller.VentaController;
import com.petsalud.backendpetsalud.entity.Usuario;
import org.springframework.hateoas.CollectionModel;
import org.springframework.hateoas.EntityModel;
import org.springframework.hateoas.Link;
import org.springframework.hateoas.server.RepresentationModelAssembler;
import org.springframework.stereotype.Component;

import java.util.List;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.methodOn;

@Component
public class UsuarioModelAssembler implements RepresentationModelAssembler<Usuario, EntityModel<Usuario>> {

    @Override
    public EntityModel<Usuario> toModel(Usuario usuario) {
        return EntityModel.of(usuario,
                linkTo(methodOn(UsuarioController.class).obtenerUsuarioPorId(usuario.getId())).withSelfRel(),
                linkTo(methodOn(UsuarioController.class).listarUsuarios()).withRel("usuarios"),
                linkTo(methodOn(MascotaController.class).listarMascotasPorPropietario(usuario.getId())).withRel("mascotas"),
                linkTo(methodOn(VentaController.class).listarVentasPorUsuario(usuario.getId())).withRel("ventas"),
                linkTo(methodOn(RecompensaController.class).listarRecompensasPorUsuario(usuario.getId())).withRel("recompensas"),
                linkTo(methodOn(NotificacionController.class).listarNotificacionesPorUsuario(usuario.getId())).withRel("notificaciones")
        );
    }

    public CollectionModel<EntityModel<Usuario>> toCollectionModel(List<Usuario> usuarios, Link selfLink) {
        List<EntityModel<Usuario>> items = usuarios.stream().map(this::toModel).toList();
        return CollectionModel.of(items, selfLink);
    }
}
