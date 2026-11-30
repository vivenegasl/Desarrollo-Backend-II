package com.petsalud.backendpetsalud.service;

import com.petsalud.backendpetsalud.entity.ExpedienteMedico;
import com.petsalud.backendpetsalud.entity.Mascota;
import com.petsalud.backendpetsalud.entity.Rol;
import com.petsalud.backendpetsalud.entity.Usuario;
import com.petsalud.backendpetsalud.repository.ExpedienteMedicoRepository;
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
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("Pruebas Unitarias - ExpedienteMedicoService")
class ExpedienteMedicoServiceTest {

    @Mock
    private ExpedienteMedicoRepository expedienteMedicoRepository;

    @Mock
    private MascotaRepository mascotaRepository;

    @Mock
    private UsuarioRepository usuarioRepository;

    @InjectMocks
    private ExpedienteMedicoServiceImpl expedienteMedicoService;

    private Mascota mascotaMock;
    private Usuario veterinarioMock;
    private ExpedienteMedico expedienteMock;

    @BeforeEach
    void setUp() {
        mascotaMock = Mascota.builder()
                .id(1L)
                .nombre("Michi")
                .especie("Felino")
                .raza("Siamés")
                .build();

        veterinarioMock = Usuario.builder()
                .id(2L)
                .nombre("Dr. Carlos")
                .apellido("Muñoz")
                .email("carlos.munoz@petsalud.cl")
                .rol(Rol.VETERINARIO)
                .build();

        expedienteMock = ExpedienteMedico.builder()
                .id(100L)
                .mascota(mascotaMock)
                .veterinario(veterinarioMock)
                .fecha(LocalDateTime.now())
                .descripcion("Consulta de urgencia por ingestión de cuerpo extraño")
                .diagnostico("Gastritis aguda por cuerpo extraño")
                .tratamiento("Suero fisiológico y protector gástrico")
                .build();
    }

    @Test
    @DisplayName("CP-EXP-01: Agregar registro médico exitosamente asignando mascota y veterinario (Camino Feliz)")
    void agregarRegistro_Exitoso() {
        // Given
        ExpedienteMedico nuevo = ExpedienteMedico.builder()
                .descripcion("Consulta de control")
                .diagnostico("Sano")
                .tratamiento("Ninguno")
                .build();

        when(mascotaRepository.findById(1L)).thenReturn(Optional.of(mascotaMock));
        when(usuarioRepository.findById(2L)).thenReturn(Optional.of(veterinarioMock));
        when(expedienteMedicoRepository.save(any(ExpedienteMedico.class))).thenAnswer(invocation -> {
            ExpedienteMedico em = invocation.getArgument(0);
            em.setId(100L);
            return em;
        });

        // When
        ExpedienteMedico resultado = expedienteMedicoService.agregarRegistro(1L, 2L, nuevo);

        // Then
        assertThat(resultado).isNotNull();
        assertThat(resultado.getId()).isEqualTo(100L);
        assertThat(resultado.getMascota()).isEqualTo(mascotaMock);
        assertThat(resultado.getVeterinario()).isEqualTo(veterinarioMock);
        assertThat(resultado.getFecha()).isNotNull();
        verify(expedienteMedicoRepository, times(1)).save(any(ExpedienteMedico.class));
    }

    @Test
    @DisplayName("CP-EXP-02: Fallo al agregar registro con mascota inexistente (Excepción de Control)")
    void agregarRegistro_MascotaInexistente_LanzaExcepcion() {
        // Given
        ExpedienteMedico nuevo = ExpedienteMedico.builder().descripcion("Ficha").build();
        when(mascotaRepository.findById(999L)).thenReturn(Optional.empty());

        // When / Then
        assertThatThrownBy(() -> expedienteMedicoService.agregarRegistro(999L, 2L, nuevo))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Mascota no encontrada");

        verify(usuarioRepository, never()).findById(anyLong());
        verify(expedienteMedicoRepository, never()).save(any(ExpedienteMedico.class));
    }

    @Test
    @DisplayName("CP-EXP-03: Fallo al agregar registro con veterinario inexistente (Excepción de Control)")
    void agregarRegistro_VeterinarioInexistente_LanzaExcepcion() {
        // Given
        ExpedienteMedico nuevo = ExpedienteMedico.builder().descripcion("Ficha").build();
        when(mascotaRepository.findById(1L)).thenReturn(Optional.of(mascotaMock));
        when(usuarioRepository.findById(999L)).thenReturn(Optional.empty());

        // When / Then
        assertThatThrownBy(() -> expedienteMedicoService.agregarRegistro(1L, 999L, nuevo))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Veterinario no encontrado");

        verify(expedienteMedicoRepository, never()).save(any(ExpedienteMedico.class));
    }

    @Test
    @DisplayName("CP-EXP-04: Obtener expediente médico por ID existente (Camino Feliz)")
    void obtenerRegistroPorId_Existente_RetornaExpediente() {
        // Given
        when(expedienteMedicoRepository.findById(100L)).thenReturn(Optional.of(expedienteMock));

        // When
        Optional<ExpedienteMedico> resultado = expedienteMedicoService.obtenerRegistroPorId(100L);

        // Then
        assertThat(resultado).isPresent();
        assertThat(resultado.get().getId()).isEqualTo(100L);
        assertThat(resultado.get().getDiagnostico()).isEqualTo("Gastritis aguda por cuerpo extraño");
    }

    @Test
    @DisplayName("CP-EXP-05: Obtener expediente por ID inexistente (Caso Borde)")
    void obtenerRegistroPorId_Inexistente_RetornaVacio() {
        // Given
        when(expedienteMedicoRepository.findById(999L)).thenReturn(Optional.empty());

        // When
        Optional<ExpedienteMedico> resultado = expedienteMedicoService.obtenerRegistroPorId(999L);

        // Then
        assertThat(resultado).isEmpty();
    }

    @Test
    @DisplayName("CP-EXP-06: Listar registros médicos por mascota (Camino Feliz)")
    void listarRegistrosPorMascota_RetornaLista() {
        // Given
        when(expedienteMedicoRepository.findByMascotaId(1L)).thenReturn(List.of(expedienteMock));

        // When
        List<ExpedienteMedico> registros = expedienteMedicoService.listarRegistrosPorMascota(1L);

        // Then
        assertThat(registros).hasSize(1);
        assertThat(registros.get(0).getMascota().getNombre()).isEqualTo("Michi");
    }

    @Test
    @DisplayName("CP-EXP-07: Eliminar registro médico por ID (Camino Feliz)")
    void eliminarRegistro_InvocacionCorrecta() {
        // Given
        doNothing().when(expedienteMedicoRepository).deleteById(100L);

        // When
        expedienteMedicoService.eliminarRegistro(100L);

        // Then
        verify(expedienteMedicoRepository, times(1)).deleteById(100L);
    }

    @Test
    @DisplayName("CP-EXP-08: Fallo al crear expediente si el usuario no tiene rol VETERINARIO (Excepción de Control)")
    void agregarRegistro_UsuarioNoEsVeterinario_LanzaExcepcion() {
        // Given
        Usuario cliente = Usuario.builder().id(3L).rol(Rol.CLIENTE).build();
        when(mascotaRepository.findById(1L)).thenReturn(Optional.of(mascotaMock));
        when(usuarioRepository.findById(3L)).thenReturn(Optional.of(cliente));

        // When / Then
        assertThatThrownBy(() -> expedienteMedicoService.agregarRegistro(1L, 3L, new ExpedienteMedico()))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("El usuario asignado no tiene el rol de veterinario");

        verify(expedienteMedicoRepository, never()).save(any(ExpedienteMedico.class));
    }
}
