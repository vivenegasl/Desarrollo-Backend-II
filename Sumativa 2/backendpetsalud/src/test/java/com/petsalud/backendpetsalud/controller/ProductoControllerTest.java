package com.petsalud.backendpetsalud.controller;

import com.petsalud.backendpetsalud.entity.Producto;
import com.petsalud.backendpetsalud.service.ProductoService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
@DisplayName("Pruebas de Controlador - ProductoController")
class ProductoControllerTest {

    private MockMvc mockMvc;

    @Mock
    private ProductoService productoService;

    @InjectMocks
    private ProductoController productoController;

    private Producto productoMock;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(productoController).build();
        productoMock = Producto.builder()
                .id(1L)
                .nombre("Alimento Dog")
                .precio(new BigDecimal("29990"))
                .stock(10)
                .categoria("Alimentos")
                .build();
    }

    @Test
    @DisplayName("POST /api/productos - Agregar producto")
    void agregarProducto_Exitoso() throws Exception {
        when(productoService.agregarProducto(any(Producto.class))).thenReturn(productoMock);

        mockMvc.perform(post("/api/productos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nombre\":\"Alimento Dog\",\"precio\":29990,\"stock\":10}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1L));
    }

    @Test
    @DisplayName("GET /api/productos/{id} - Obtener por ID existente")
    void obtenerProductoPorId_Existente() throws Exception {
        when(productoService.obtenerProductoPorId(1L)).thenReturn(Optional.of(productoMock));

        mockMvc.perform(get("/api/productos/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1L));
    }

    @Test
    @DisplayName("GET /api/productos/{id} - Producto no encontrado")
    void obtenerProductoPorId_NoEncontrado() throws Exception {
        when(productoService.obtenerProductoPorId(99L)).thenReturn(Optional.empty());

        mockMvc.perform(get("/api/productos/99"))
                .andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("PUT /api/productos/{id} - Actualizar producto")
    void actualizarProducto_Exitoso() throws Exception {
        when(productoService.actualizarProducto(eq(1L), any(Producto.class))).thenReturn(productoMock);

        mockMvc.perform(put("/api/productos/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nombre\":\"Alimento Dog Premium\",\"precio\":32990,\"stock\":12}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nombre").value("Alimento Dog"));
    }

    @Test
    @DisplayName("DELETE /api/productos/{id} - Eliminar producto")
    void eliminarProducto_Exitoso() throws Exception {
        doNothing().when(productoService).eliminarProducto(1L);

        mockMvc.perform(delete("/api/productos/1"))
                .andExpect(status().isNoContent());
    }

    @Test
    @DisplayName("GET /api/productos - Listar todos los productos")
    void listarProductos_Exitoso() throws Exception {
        when(productoService.listarProductos()).thenReturn(List.of(productoMock));

        mockMvc.perform(get("/api/productos"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(1L));
    }

    @Test
    @DisplayName("GET /api/productos/categoria - Listar por categoría")
    void listarProductosPorCategoria_Exitoso() throws Exception {
        when(productoService.listarProductosPorCategoria("Alimentos")).thenReturn(List.of(productoMock));

        mockMvc.perform(get("/api/productos/categoria").param("categoria", "Alimentos"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(1L));
    }

    @Test
    @DisplayName("GET /api/productos/stock-bajo - Listar stock bajo")
    void listarProductosConStockBajo_Exitoso() throws Exception {
        when(productoService.listarProductosConStockBajo(5)).thenReturn(List.of(productoMock));

        mockMvc.perform(get("/api/productos/stock-bajo").param("cantidad", "5"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(1L));
    }
}
