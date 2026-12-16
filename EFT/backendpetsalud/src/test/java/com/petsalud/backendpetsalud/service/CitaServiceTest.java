package com.petsalud.backendpetsalud.service;

import com.petsalud.backendpetsalud.entity.Cita;
import com.petsalud.backendpetsalud.entity.Mascota;
import com.petsalud.backendpetsalud.entity.Rol;
import com.petsalud.backendpetsalud.entity.Usuario;
import com.petsalud.backendpetsalud.repository.CitaRepository;
import com.petsalud.backendpetsalud.repository.MascotaRepository;
import com.petsalud.backendpetsalud.repository.UsuarioRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("Pruebas TDD de Reglas de Negocio - CitaService")
class CitaServiceTest {

    @Mock
    private CitaRepository citaRepository;

    @Mock
    private MascotaRepository mascotaRepository;

    @Mock
    private UsuarioRepository usuarioRepository;

    @InjectMocks
    private CitaServiceImpl citaService;

    private Mascota mascota;
    private Usuario veterinario;
    private LocalDateTime fechaCita;

    @BeforeEach
    void setUp() {
        fechaCita = LocalDateTime.of(2026, 12, 20, 10, 30);
        mascota = Mascota.builder().id(1L).nombre("Max").especie("Canino").build();
        veterinario = Usuario.builder().id(2L).nombre("Camila").rol(Rol.VETERINARIO).build();
    }

    @Test
    @DisplayName("CP-CIT-01: Agendar cita válida cuando veterinario tiene disponibilidad")
    void agendarCita_Valida_GuardaEnEstadoAgendada() {
        when(mascotaRepository.findById(1L)).thenReturn(Optional.of(mascota));
        when(usuarioRepository.findById(2L)).thenReturn(Optional.of(veterinario));
        when(citaRepository.existsByVeterinarioIdAndFechaHoraAndEstadoNot(2L, fechaCita, "Cancelada")).thenReturn(false);
        when(citaRepository.save(any(Cita.class))).thenAnswer(inv -> inv.getArgument(0));

        Cita resultado = citaService.agendarCita(1L, 2L, fechaCita, "Control preventivo");

        assertThat(resultado.getEstado()).isEqualTo("Agendada");
        assertThat(resultado.getVeterinario().getRol()).isEqualTo(Rol.VETERINARIO);
        verify(citaRepository).save(any(Cita.class));
    }

    @Test
    @DisplayName("CP-CIT-02: Rechazar agendamiento si el veterinario ya tiene cita en ese horario")
    void agendarCita_HorarioOcupado_LanzaExcepcionConflicto() {
        when(mascotaRepository.findById(1L)).thenReturn(Optional.of(mascota));
        when(usuarioRepository.findById(2L)).thenReturn(Optional.of(veterinario));
        when(citaRepository.existsByVeterinarioIdAndFechaHoraAndEstadoNot(2L, fechaCita, "Cancelada")).thenReturn(true);

        assertThatThrownBy(() -> citaService.agendarCita(1L, 2L, fechaCita, "Control"))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("ya tiene una cita agendada");

        verify(citaRepository, never()).save(any(Cita.class));
    }

    @Test
    @DisplayName("CP-CIT-03: Rechazar agendamiento si el usuario asignado no tiene rol VETERINARIO")
    void agendarCita_UsuarioSinRolVeterinario_LanzaExcepcion() {
        Usuario cliente = Usuario.builder().id(3L).rol(Rol.CLIENTE).build();
        when(mascotaRepository.findById(1L)).thenReturn(Optional.of(mascota));
        when(usuarioRepository.findById(3L)).thenReturn(Optional.of(cliente));

        assertThatThrownBy(() -> citaService.agendarCita(1L, 3L, fechaCita, "Control"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("rol de veterinario");
    }

    @Test
    @DisplayName("CP-CIT-04: Rechazar estado inválido en máquina de estados (ej. 'Perdida')")
    void actualizarEstadoCita_EstadoInvalido_LanzaExcepcion() {
        assertThatThrownBy(() -> citaService.actualizarEstadoCita(10L, "Perdida"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Estado de cita inválido");

        verify(citaRepository, never()).save(any(Cita.class));
    }

    @Test
    @DisplayName("CP-CIT-05: Impedir reactivar o completar una cita previamente cancelada")
    void actualizarEstadoCita_DesdeCanceladaACompletada_LanzaExcepcion() {
        Cita cancelada = Cita.builder().id(10L).estado("Cancelada").build();
        when(citaRepository.findById(10L)).thenReturn(Optional.of(cancelada));

        assertThatThrownBy(() -> citaService.actualizarEstadoCita(10L, "Completada"))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("previamente cancelada");
    }

    @Test
    @DisplayName("CP-CIT-06: Cancelar cita conserva el historial cambiando estado a 'Cancelada' (sin deleteById)")
    void cancelarCita_CambiaEstadoSinEliminarRegistro() {
        Cita agendada = Cita.builder().id(10L).estado("Agendada").build();
        when(citaRepository.findById(10L)).thenReturn(Optional.of(agendada));
        when(citaRepository.save(any(Cita.class))).thenAnswer(inv -> inv.getArgument(0));

        Cita resultado = citaService.cancelarCita(10L);

        assertThat(resultado.getEstado()).isEqualTo("Cancelada");
        verify(citaRepository).save(agendada);
        verify(citaRepository, never()).deleteById(anyLong());
    }
}
