package com.petsalud.backendpetsalud.controller;

import com.petsalud.backendpetsalud.entity.Mascota;
import com.petsalud.backendpetsalud.service.MascotaService;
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

import java.util.List;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
@DisplayName("Pruebas de Controlador - MascotaController")
class MascotaControllerTest {

    private MockMvc mockMvc;

    @Mock
    private MascotaService mascotaService;

    @InjectMocks
    private MascotaController mascotaController;

    private Mascota mascotaMock;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(mascotaController).build();
        mascotaMock = Mascota.builder()
                .id(1L)
                .nombre("Bobby")
                .especie("Canino")
                .raza("Labrador")
                .build();
    }

    @Test
    @DisplayName("POST /api/mascotas/propietario/{id} - Registrar mascota")
    void registrarMascota_Exitoso() throws Exception {
        when(mascotaService.registrarMascota(any(Mascota.class), eq(1L))).thenReturn(mascotaMock);

        mockMvc.perform(post("/api/mascotas/propietario/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nombre\":\"Bobby\",\"especie\":\"Canino\",\"raza\":\"Labrador\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1L))
                .andExpect(jsonPath("$.nombre").value("Bobby"));
    }

    @Test
    @DisplayName("GET /api/mascotas/{id} - Obtener mascota por ID")
    void obtenerMascotaPorId_Existente() throws Exception {
        when(mascotaService.obtenerMascotaPorId(1L)).thenReturn(Optional.of(mascotaMock));

        mockMvc.perform(get("/api/mascotas/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1L));
    }

    @Test
    @DisplayName("GET /api/mascotas/{id} - Mascota no encontrada")
    void obtenerMascotaPorId_NoEncontrada() throws Exception {
        when(mascotaService.obtenerMascotaPorId(99L)).thenReturn(Optional.empty());

        mockMvc.perform(get("/api/mascotas/99"))
                .andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("PUT /api/mascotas/{id} - Actualizar mascota")
    void actualizarMascota_Exitoso() throws Exception {
        when(mascotaService.actualizarMascota(eq(1L), any(Mascota.class))).thenReturn(mascotaMock);

        mockMvc.perform(put("/api/mascotas/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nombre\":\"Bobby\",\"especie\":\"Canino\",\"raza\":\"Labrador\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nombre").value("Bobby"));
    }

    @Test
    @DisplayName("DELETE /api/mascotas/{id} - Eliminar mascota")
    void eliminarMascota_Exitoso() throws Exception {
        doNothing().when(mascotaService).eliminarMascota(1L);

        mockMvc.perform(delete("/api/mascotas/1"))
                .andExpect(status().isNoContent());
    }

    @Test
    @DisplayName("GET /api/mascotas/propietario/{id} - Listar por propietario")
    void listarMascotasPorPropietario_Exitoso() throws Exception {
        when(mascotaService.listarMascotasPorPropietario(1L)).thenReturn(List.of(mascotaMock));

        mockMvc.perform(get("/api/mascotas/propietario/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(1L));
    }
}
