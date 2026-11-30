package com.petsalud.backendpetsalud.controller;

import com.petsalud.backendpetsalud.entity.Venta;
import com.petsalud.backendpetsalud.service.VentaService;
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

import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
@DisplayName("Pruebas de Controlador - VentaController")
class VentaControllerTest {

    private MockMvc mockMvc;

    @Mock
    private VentaService ventaService;

    @InjectMocks
    private VentaController ventaController;

    private Venta ventaMock;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(ventaController).build();
        ventaMock = Venta.builder()
                .id(1L)
                .total(new BigDecimal("35000"))
                .build();
    }

    @Test
    @DisplayName("POST /api/ventas - Realizar venta")
    void realizarVenta_Exitoso() throws Exception {
        when(ventaService.realizarVenta(eq(1L), anyList())).thenReturn(ventaMock);

        mockMvc.perform(post("/api/ventas")
                        .param("usuarioId", "1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("[101, 102]"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1L))
                .andExpect(jsonPath("$.total").value(35000));
    }

    @Test
    @DisplayName("GET /api/ventas/{id} - Obtener por ID existente")
    void obtenerVentaPorId_Existente() throws Exception {
        when(ventaService.obtenerVentaPorId(1L)).thenReturn(Optional.of(ventaMock));

        mockMvc.perform(get("/api/ventas/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1L));
    }

    @Test
    @DisplayName("GET /api/ventas/{id} - Venta no encontrada")
    void obtenerVentaPorId_NoEncontrada() throws Exception {
        when(ventaService.obtenerVentaPorId(99L)).thenReturn(Optional.empty());

        mockMvc.perform(get("/api/ventas/99"))
                .andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("GET /api/ventas/usuario/{id} - Listar por usuario")
    void listarVentasPorUsuario_Exitoso() throws Exception {
        when(ventaService.listarVentasPorUsuario(1L)).thenReturn(List.of(ventaMock));

        mockMvc.perform(get("/api/ventas/usuario/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(1L));
    }

    @Test
    @DisplayName("GET /api/ventas - Listar todas las ventas")
    void listarTodasLasVentas_Exitoso() throws Exception {
        when(ventaService.listarTodasLasVentas()).thenReturn(List.of(ventaMock));

        mockMvc.perform(get("/api/ventas"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(1L));
    }
}
