package com.petsalud.backendpetsalud.hateoas;

import com.petsalud.backendpetsalud.controller.ProductoController;
import com.petsalud.backendpetsalud.entity.Producto;
import org.springframework.hateoas.CollectionModel;
import org.springframework.hateoas.EntityModel;
import org.springframework.hateoas.Link;
import org.springframework.hateoas.server.RepresentationModelAssembler;
import org.springframework.stereotype.Component;

import java.util.List;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.methodOn;

@Component
public class ProductoModelAssembler implements RepresentationModelAssembler<Producto, EntityModel<Producto>> {

    @Override
    public EntityModel<Producto> toModel(Producto producto) {
        EntityModel<Producto> model = EntityModel.of(producto,
                linkTo(methodOn(ProductoController.class).obtenerProductoPorId(producto.getId())).withSelfRel(),
                linkTo(methodOn(ProductoController.class).listarProductos()).withRel("productos")
        );

        if (producto.getCategoria() != null && !producto.getCategoria().isBlank()) {
            model.add(linkTo(methodOn(ProductoController.class).listarProductosPorCategoria(producto.getCategoria()))
                    .withRel("misma-categoria"));
        }

        return model;
    }

    public CollectionModel<EntityModel<Producto>> toCollectionModel(List<Producto> productos, Link selfLink) {
        List<EntityModel<Producto>> items = productos.stream().map(this::toModel).toList();
        return CollectionModel.of(items, selfLink);
    }
}
