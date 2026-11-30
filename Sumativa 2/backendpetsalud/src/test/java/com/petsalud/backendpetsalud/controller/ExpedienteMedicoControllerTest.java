package com.petsalud.backendpetsalud.controller;

import com.petsalud.backendpetsalud.entity.ExpedienteMedico;
import com.petsalud.backendpetsalud.service.ExpedienteMedicoService;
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
@DisplayName("Pruebas de Controlador - ExpedienteMedicoController")
class ExpedienteMedicoControllerTest {

    private MockMvc mockMvc;

    @Mock
    private ExpedienteMedicoService expedienteMedicoService;

    @InjectMocks
    private ExpedienteMedicoController expedienteMedicoController;

    private ExpedienteMedico expedienteMock;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(expedienteMedicoController).build();
        expedienteMock = ExpedienteMedico.builder()
                .id(1L)
                .descripcion("Control clínico")
                .diagnostico("Sano")
                .tratamiento("Ninguno")
                .build();
    }

    @Test
    @DisplayName("POST /api/expedientes - Agregar registro médico")
    void agregarRegistro_Exitoso() throws Exception {
        when(expedienteMedicoService.agregarRegistro(eq(1L), eq(2L), any(ExpedienteMedico.class)))
                .thenReturn(expedienteMock);

        mockMvc.perform(post("/api/expedientes")
                        .param("mascotaId", "1")
                        .param("veterinarioId", "2")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"descripcion\":\"Control clínico\",\"diagnostico\":\"Sano\",\"tratamiento\":\"Ninguno\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1L))
                .andExpect(jsonPath("$.diagnostico").value("Sano"));
    }

    @Test
    @DisplayName("GET /api/expedientes/{id} - Obtener por ID existente")
    void obtenerRegistroPorId_Existente() throws Exception {
        when(expedienteMedicoService.obtenerRegistroPorId(1L)).thenReturn(Optional.of(expedienteMock));

        mockMvc.perform(get("/api/expedientes/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1L));
    }

    @Test
    @DisplayName("GET /api/expedientes/{id} - Registro no encontrado")
    void obtenerRegistroPorId_NoEncontrado() throws Exception {
        when(expedienteMedicoService.obtenerRegistroPorId(99L)).thenReturn(Optional.empty());

        mockMvc.perform(get("/api/expedientes/99"))
                .andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("GET /api/expedientes/mascota/{id} - Listar por mascota")
    void listarRegistrosPorMascota_Exitoso() throws Exception {
        when(expedienteMedicoService.listarRegistrosPorMascota(1L)).thenReturn(List.of(expedienteMock));

        mockMvc.perform(get("/api/expedientes/mascota/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(1L));
    }

    @Test
    @DisplayName("DELETE /api/expedientes/{id} - Eliminar expediente")
    void eliminarRegistro_Exitoso() throws Exception {
        doNothing().when(expedienteMedicoService).eliminarRegistro(1L);

        mockMvc.perform(delete("/api/expedientes/1"))
                .andExpect(status().isNoContent());
    }
}
