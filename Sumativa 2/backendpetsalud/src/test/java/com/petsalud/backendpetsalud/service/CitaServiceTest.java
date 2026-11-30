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
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("Pruebas Unitarias - CitaService")
class CitaServiceTest {

    @Mock
    private CitaRepository citaRepository;

    @Mock
    private MascotaRepository mascotaRepository;

    @Mock
    private UsuarioRepository usuarioRepository;

    @InjectMocks
    private CitaServiceImpl citaService;

    private Mascota mascotaMock;
    private Usuario veterinarioMock;
    private Cita citaMock;
    private LocalDateTime fechaHora;

    @BeforeEach
    void setUp() {
        fechaHora = LocalDateTime.now().plusDays(1);

        mascotaMock = Mascota.builder()
                .id(1L)
                .nombre("Bobby")
                .especie("Canino")
                .raza("Labrador")
                .build();

        veterinarioMock = Usuario.builder()
                .id(2L)
                .nombre("Dra. Paula")
                .apellido("Gómez")
                .email("paula.gomez@petsalud.cl")
                .rol(Rol.VETERINARIO)
                .build();

        citaMock = Cita.builder()
                .id(10L)
                .mascota(mascotaMock)
                .veterinario(veterinarioMock)
                .fechaHora(fechaHora)
                .motivo("Control anual y vacunas")
                .estado("Agendada")
                .build();
    }

    @Test
    @DisplayName("CP-CIT-01: Agendar cita exitosamente con mascota y veterinario válidos (Camino Feliz)")
    void agendarCita_Exitoso() {
        // Given
        when(mascotaRepository.findById(1L)).thenReturn(Optional.of(mascotaMock));
        when(usuarioRepository.findById(2L)).thenReturn(Optional.of(veterinarioMock));
        when(citaRepository.save(any(Cita.class))).thenReturn(citaMock);

        // When
        Cita resultado = citaService.agendarCita(1L, 2L, fechaHora, "Control anual y vacunas");

        // Then
        assertThat(resultado).isNotNull();
        assertThat(resultado.getEstado()).isEqualTo("Agendada");
        assertThat(resultado.getMascota().getNombre()).isEqualTo("Bobby");
        assertThat(resultado.getVeterinario().getEmail()).isEqualTo("paula.gomez@petsalud.cl");
        verify(citaRepository, times(1)).save(any(Cita.class));
    }

    @Test
    @DisplayName("CP-CIT-02: Fallo al agendar cita con mascota no encontrada (Excepción de Control)")
    void agendarCita_MascotaNoEncontrada_LanzaExcepcion() {
        // Given
        when(mascotaRepository.findById(99L)).thenReturn(Optional.empty());

        // When / Then
        assertThatThrownBy(() -> citaService.agendarCita(99L, 2L, fechaHora, "Control"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Mascota no encontrada");

        verify(usuarioRepository, never()).findById(anyLong());
        verify(citaRepository, never()).save(any(Cita.class));
    }

    @Test
    @DisplayName("CP-CIT-03: Fallo al agendar cita con veterinario no encontrado (Excepción de Control)")
    void agendarCita_VeterinarioNoEncontrado_LanzaExcepcion() {
        // Given
        when(mascotaRepository.findById(1L)).thenReturn(Optional.of(mascotaMock));
        when(usuarioRepository.findById(99L)).thenReturn(Optional.empty());

        // When / Then
        assertThatThrownBy(() -> citaService.agendarCita(1L, 99L, fechaHora, "Control"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Veterinario no encontrado");

        verify(citaRepository, never()).save(any(Cita.class));
    }

    @Test
    @DisplayName("CP-CIT-04: Obtener cita por ID existente (Camino Feliz)")
    void obtenerCitaPorId_Existente_RetornaCita() {
        // Given
        when(citaRepository.findById(10L)).thenReturn(Optional.of(citaMock));

        // When
        Optional<Cita> resultado = citaService.obtenerCitaPorId(10L);

        // Then
        assertThat(resultado).isPresent();
        assertThat(resultado.get().getId()).isEqualTo(10L);
        assertThat(resultado.get().getMotivo()).isEqualTo("Control anual y vacunas");
    }

    @Test
    @DisplayName("CP-CIT-05: Obtener cita por ID inexistente (Caso Borde)")
    void obtenerCitaPorId_Inexistente_RetornaVacio() {
        // Given
        when(citaRepository.findById(999L)).thenReturn(Optional.empty());

        // When
        Optional<Cita> resultado = citaService.obtenerCitaPorId(999L);

        // Then
        assertThat(resultado).isEmpty();
    }

    @Test
    @DisplayName("CP-CIT-06: Actualizar estado de cita exitosamente (Camino Feliz)")
    void actualizarEstadoCita_Exitoso() {
        // Given
        when(citaRepository.findById(10L)).thenReturn(Optional.of(citaMock));
        when(citaRepository.save(any(Cita.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // When
        Cita actualizada = citaService.actualizarEstadoCita(10L, "Completada");

        // Then
        assertThat(actualizada).isNotNull();
        assertThat(actualizada.getEstado()).isEqualTo("Completada");
        verify(citaRepository, times(1)).save(citaMock);
    }

    @Test
    @DisplayName("CP-CIT-07: Fallo al actualizar estado de cita inexistente (Excepción de Control)")
    void actualizarEstadoCita_Inexistente_LanzaExcepcion() {
        // Given
        when(citaRepository.findById(999L)).thenReturn(Optional.empty());

        // When / Then
        assertThatThrownBy(() -> citaService.actualizarEstadoCita(999L, "Cancelada"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Cita no encontrada");

        verify(citaRepository, never()).save(any(Cita.class));
    }

    @Test
    @DisplayName("CP-CIT-08: Cancelar cita por ID invocando eliminación (Camino Feliz)")
    void cancelarCita_Exitoso() {
        // Given
        doNothing().when(citaRepository).deleteById(10L);

        // When
        citaService.cancelarCita(10L);

        // Then
        verify(citaRepository, times(1)).deleteById(10L);
    }

    @Test
    @DisplayName("CP-CIT-09: Listar citas por ID de mascota (Camino Feliz)")
    void listarCitasPorMascota_RetornaLista() {
        // Given
        when(citaRepository.findByMascotaId(1L)).thenReturn(List.of(citaMock));

        // When
        List<Cita> citas = citaService.listarCitasPorMascota(1L);

        // Then
        assertThat(citas).hasSize(1);
        assertThat(citas.get(0).getMascota().getId()).isEqualTo(1L);
    }

    @Test
    @DisplayName("CP-CIT-10: Listar citas por ID de veterinario (Camino Feliz)")
    void listarCitasPorVeterinario_RetornaLista() {
        // Given
        when(citaRepository.findByVeterinarioId(2L)).thenReturn(List.of(citaMock));

        // When
        List<Cita> citas = citaService.listarCitasPorVeterinario(2L);

        // Then
        assertThat(citas).hasSize(1);
        assertThat(citas.get(0).getVeterinario().getId()).isEqualTo(2L);
    }

    @Test
    @DisplayName("CP-CIT-11: Listar citas dentro de un rango de fechas (Camino Feliz)")
    void listarCitasEntreFechas_RetornaLista() {
        // Given
        LocalDateTime inicio = fechaHora.minusHours(1);
        LocalDateTime fin = fechaHora.plusHours(1);
        when(citaRepository.findByFechaHoraBetween(inicio, fin)).thenReturn(List.of(citaMock));

        // When
        List<Cita> citas = citaService.listarCitasEntreFechas(inicio, fin);

        // Then
        assertThat(citas).hasSize(1);
        assertThat(citas.get(0).getId()).isEqualTo(10L);
    }

    @Test
    @DisplayName("CP-CIT-12: Fallo al agendar cita si el usuario asignado no posee rol VETERINARIO (Excepción de Control)")
    void agendarCita_UsuarioNoEsVeterinario_LanzaExcepcion() {
        // Given
        Usuario cliente = Usuario.builder().id(3L).rol(Rol.CLIENTE).build();
        when(mascotaRepository.findById(1L)).thenReturn(Optional.of(mascotaMock));
        when(usuarioRepository.findById(3L)).thenReturn(Optional.of(cliente));

        // When / Then
        assertThatThrownBy(() -> citaService.agendarCita(1L, 3L, fechaHora, "Consulta"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("El usuario asignado no tiene el rol de veterinario");

        verify(citaRepository, never()).save(any(Cita.class));
    }
}
