package com.petsalud.backendpetsalud.controller;

import com.petsalud.backendpetsalud.entity.Cita;
import com.petsalud.backendpetsalud.service.CitaService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
@DisplayName("Pruebas de Controlador - CitaController")
class CitaControllerTest {

    private MockMvc mockMvc;

    @Mock
    private CitaService citaService;

    @InjectMocks
    private CitaController citaController;

    private Cita citaMock;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(citaController).build();
        citaMock = Cita.builder()
                .id(1L)
                .fechaHora(LocalDateTime.now())
                .motivo("Vacunación")
                .estado("Agendada")
                .build();
    }

    @Test
    @DisplayName("POST /api/citas - Agendar cita exitosamente")
    void agendarCita_Exitoso() throws Exception {
        when(citaService.agendarCita(eq(1L), eq(2L), any(LocalDateTime.class), eq("Vacunación")))
                .thenReturn(citaMock);

        mockMvc.perform(post("/api/citas")
                        .param("mascotaId", "1")
                        .param("veterinarioId", "2")
                        .param("fechaHora", "2026-12-01T10:00:00")
                        .param("motivo", "Vacunación"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1L))
                .andExpect(jsonPath("$.estado").value("Agendada"));
    }

    @Test
    @DisplayName("GET /api/citas/{id} - Obtener cita existente")
    void obtenerCitaPorId_Existente() throws Exception {
        when(citaService.obtenerCitaPorId(1L)).thenReturn(Optional.of(citaMock));

        mockMvc.perform(get("/api/citas/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1L));
    }

    @Test
    @DisplayName("GET /api/citas/{id} - Cita no encontrada")
    void obtenerCitaPorId_NoEncontrada() throws Exception {
        when(citaService.obtenerCitaPorId(99L)).thenReturn(Optional.empty());

        mockMvc.perform(get("/api/citas/99"))
                .andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("PUT /api/citas/{id}/estado - Actualizar estado")
    void actualizarEstadoCita_Exitoso() throws Exception {
        citaMock.setEstado("Completada");
        when(citaService.actualizarEstadoCita(1L, "Completada")).thenReturn(citaMock);

        mockMvc.perform(put("/api/citas/1/estado").param("estado", "Completada"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.estado").value("Completada"));
    }

    @Test
    @DisplayName("DELETE /api/citas/{id} - Cancelar cita")
    void cancelarCita_Exitoso() throws Exception {
        doNothing().when(citaService).cancelarCita(1L);

        mockMvc.perform(delete("/api/citas/1"))
                .andExpect(status().isNoContent());
    }

    @Test
    @DisplayName("GET /api/citas/mascota/{id} - Listar citas por mascota")
    void listarCitasPorMascota_Exitoso() throws Exception {
        when(citaService.listarCitasPorMascota(1L)).thenReturn(List.of(citaMock));

        mockMvc.perform(get("/api/citas/mascota/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(1L));
    }

    @Test
    @DisplayName("GET /api/citas/veterinario/{id} - Listar citas por veterinario")
    void listarCitasPorVeterinario_Exitoso() throws Exception {
        when(citaService.listarCitasPorVeterinario(2L)).thenReturn(List.of(citaMock));

        mockMvc.perform(get("/api/citas/veterinario/2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(1L));
    }

    @Test
    @DisplayName("GET /api/citas/entre-fechas - Listar citas en rango")
    void listarCitasEntreFechas_Exitoso() throws Exception {
        when(citaService.listarCitasEntreFechas(any(LocalDateTime.class), any(LocalDateTime.class)))
                .thenReturn(List.of(citaMock));

        mockMvc.perform(get("/api/citas/entre-fechas")
                        .param("inicio", "2026-12-01T08:00:00")
                        .param("fin", "2026-12-01T20:00:00"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(1L));
    }
}
