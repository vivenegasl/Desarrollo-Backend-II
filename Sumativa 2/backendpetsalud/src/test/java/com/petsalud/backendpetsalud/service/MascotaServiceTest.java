package com.petsalud.backendpetsalud.service;

import com.petsalud.backendpetsalud.entity.Mascota;
import com.petsalud.backendpetsalud.entity.Rol;
import com.petsalud.backendpetsalud.entity.Usuario;
import com.petsalud.backendpetsalud.repository.MascotaRepository;
import com.petsalud.backendpetsalud.repository.UsuarioRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("Pruebas Unitarias - MascotaService")
class MascotaServiceTest {

    @Mock
    private MascotaRepository mascotaRepository;

    @Mock
    private UsuarioRepository usuarioRepository;

    @InjectMocks
    private MascotaServiceImpl mascotaService;

    private Usuario propietarioMock;
    private Mascota mascotaMock;

    @BeforeEach
    void setUp() {
        propietarioMock = Usuario.builder()
                .id(1L)
                .nombre("Víctor")
                .apellido("Venegas")
                .email("victor.venegas@petsalud.cl")
                .rol(Rol.CLIENTE)
                .build();

        mascotaMock = Mascota.builder()
                .id(10L)
                .nombre("Thor")
                .especie("Canino")
                .raza("Pastor Alemán")
                .sexo("Macho")
                .fechaNacimiento(LocalDate.of(2021, 5, 20))
                .propietario(propietarioMock)
                .build();
    }

    @Test
    @DisplayName("CP-MAS-01: Registrar mascota exitosamente vinculando propietario (Camino Feliz)")
    void registrarMascota_Exitoso() {
        // Given
        Mascota nueva = Mascota.builder()
                .nombre("Thor")
                .especie("Canino")
                .raza("Pastor Alemán")
                .sexo("Macho")
                .fechaNacimiento(LocalDate.of(2021, 5, 20))
                .build();

        when(usuarioRepository.findById(1L)).thenReturn(Optional.of(propietarioMock));
        when(mascotaRepository.save(any(Mascota.class))).thenAnswer(invocation -> {
            Mascota m = invocation.getArgument(0);
            m.setId(10L);
            return m;
        });

        // When
        Mascota resultado = mascotaService.registrarMascota(nueva, 1L);

        // Then
        assertThat(resultado).isNotNull();
        assertThat(resultado.getId()).isEqualTo(10L);
        assertThat(resultado.getPropietario()).isEqualTo(propietarioMock);
        verify(mascotaRepository, times(1)).save(any(Mascota.class));
    }

    @Test
    @DisplayName("CP-MAS-02: Fallo al registrar mascota con propietario inexistente (Excepción de Control)")
    void registrarMascota_PropietarioInexistente_LanzaExcepcion() {
        // Given
        Mascota nueva = Mascota.builder().nombre("Thor").build();
        when(usuarioRepository.findById(999L)).thenReturn(Optional.empty());

        // When / Then
        assertThatThrownBy(() -> mascotaService.registrarMascota(nueva, 999L))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Propietario no encontrado");

        verify(mascotaRepository, never()).save(any(Mascota.class));
    }

    @Test
    @DisplayName("CP-MAS-03: Obtener mascota por ID existente (Camino Feliz)")
    void obtenerMascotaPorId_Existente_RetornaMascota() {
        // Given
        when(mascotaRepository.findById(10L)).thenReturn(Optional.of(mascotaMock));

        // When
        Optional<Mascota> resultado = mascotaService.obtenerMascotaPorId(10L);

        // Then
        assertThat(resultado).isPresent();
        assertThat(resultado.get().getId()).isEqualTo(10L);
        assertThat(resultado.get().getNombre()).isEqualTo("Thor");
    }

    @Test
    @DisplayName("CP-MAS-04: Obtener mascota por ID inexistente (Caso Borde)")
    void obtenerMascotaPorId_Inexistente_RetornaVacio() {
        // Given
        when(mascotaRepository.findById(999L)).thenReturn(Optional.empty());

        // When
        Optional<Mascota> resultado = mascotaService.obtenerMascotaPorId(999L);

        // Then
        assertThat(resultado).isEmpty();
    }

    @Test
    @DisplayName("CP-MAS-05: Actualizar datos de mascota existente (Camino Feliz)")
    void actualizarMascota_Exitoso() {
        // Given
        Mascota datosActualizados = Mascota.builder()
                .nombre("Thor El Conquistador")
                .especie("Canino")
                .raza("Pastor Alemán Puro")
                .sexo("Macho")
                .fechaNacimiento(LocalDate.of(2021, 5, 20))
                .build();

        when(mascotaRepository.findById(10L)).thenReturn(Optional.of(mascotaMock));
        when(mascotaRepository.save(any(Mascota.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // When
        Mascota resultado = mascotaService.actualizarMascota(10L, datosActualizados);

        // Then
        assertThat(resultado).isNotNull();
        assertThat(resultado.getNombre()).isEqualTo("Thor El Conquistador");
        assertThat(resultado.getRaza()).isEqualTo("Pastor Alemán Puro");
        verify(mascotaRepository, times(1)).save(mascotaMock);
    }

    @Test
    @DisplayName("CP-MAS-06: Fallo al actualizar mascota inexistente (Excepción de Control)")
    void actualizarMascota_Inexistente_LanzaExcepcion() {
        // Given
        Mascota datosActualizados = Mascota.builder().nombre("Max").build();
        when(mascotaRepository.findById(999L)).thenReturn(Optional.empty());

        // When / Then
        assertThatThrownBy(() -> mascotaService.actualizarMascota(999L, datosActualizados))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Mascota no encontrada");

        verify(mascotaRepository, never()).save(any(Mascota.class));
    }

    @Test
    @DisplayName("CP-MAS-07: Eliminar mascota por ID invocando repositorio (Camino Feliz)")
    void eliminarMascota_InvocacionCorrecta() {
        // Given
        doNothing().when(mascotaRepository).deleteById(10L);

        // When
        mascotaService.eliminarMascota(10L);

        // Then
        verify(mascotaRepository, times(1)).deleteById(10L);
    }

    @Test
    @DisplayName("CP-MAS-08: Listar mascotas por ID de propietario (Camino Feliz)")
    void listarMascotasPorPropietario_RetornaLista() {
        // Given
        when(mascotaRepository.findByPropietarioId(1L)).thenReturn(List.of(mascotaMock));

        // When
        List<Mascota> mascotas = mascotaService.listarMascotasPorPropietario(1L);

        // Then
        assertThat(mascotas).hasSize(1);
        assertThat(mascotas.get(0).getPropietario().getId()).isEqualTo(1L);
    }
}
