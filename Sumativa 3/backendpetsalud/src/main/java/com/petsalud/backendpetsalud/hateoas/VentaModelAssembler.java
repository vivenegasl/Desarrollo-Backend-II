package com.petsalud.backendpetsalud.hateoas;

import com.petsalud.backendpetsalud.controller.ProductoController;
import com.petsalud.backendpetsalud.controller.RecompensaController;
import com.petsalud.backendpetsalud.controller.VentaController;
import com.petsalud.backendpetsalud.entity.Venta;
import org.springframework.hateoas.CollectionModel;
import org.springframework.hateoas.EntityModel;
import org.springframework.hateoas.Link;
import org.springframework.hateoas.server.RepresentationModelAssembler;
import org.springframework.stereotype.Component;

import java.util.List;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.methodOn;

@Component
public class VentaModelAssembler implements RepresentationModelAssembler<Venta, EntityModel<Venta>> {

    @Override
    public EntityModel<Venta> toModel(Venta venta) {
        EntityModel<Venta> model = EntityModel.of(venta,
                linkTo(methodOn(VentaController.class).obtenerVentaPorId(venta.getId())).withSelfRel(),
                linkTo(methodOn(VentaController.class).listarTodasLasVentas()).withRel("ventas"),
                linkTo(methodOn(ProductoController.class).listarProductos()).withRel("catalogo-productos")
        );

        if (venta.getUsuario() != null && venta.getUsuario().getId() != null) {
            Long usuarioId = venta.getUsuario().getId();
            model.add(linkTo(methodOn(VentaController.class).listarVentasPorUsuario(usuarioId)).withRel("ventas-cliente"));
            model.add(linkTo(methodOn(RecompensaController.class).listarRecompensasPorUsuario(usuarioId)).withRel("recompensas-cliente"));
        }

        return model;
    }

    public CollectionModel<EntityModel<Venta>> toCollectionModel(List<Venta> ventas, Link selfLink) {
        List<EntityModel<Venta>> items = ventas.stream().map(this::toModel).toList();
        return CollectionModel.of(items, selfLink);
    }
}
