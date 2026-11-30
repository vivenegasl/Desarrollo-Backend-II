package com.petsalud.backendpetsalud.service;

import com.petsalud.backendpetsalud.entity.Recompensa;
import com.petsalud.backendpetsalud.entity.Rol;
import com.petsalud.backendpetsalud.entity.Usuario;
import com.petsalud.backendpetsalud.repository.RecompensaRepository;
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
@DisplayName("Pruebas Unitarias - RecompensaService")
class RecompensaServiceTest {

    @Mock
    private RecompensaRepository recompensaRepository;

    @Mock
    private UsuarioRepository usuarioRepository;

    @InjectMocks
    private RecompensaServiceImpl recompensaService;

    private Usuario usuarioMock;
    private Recompensa recompensaMock;

    @BeforeEach
    void setUp() {
        usuarioMock = Usuario.builder()
                .id(1L)
                .nombre("Andrea")
                .email("andrea@petsalud.cl")
                .rol(Rol.CLIENTE)
                .build();

        recompensaMock = Recompensa.builder()
                .id(5L)
                .puntos(150)
                .descripcion("Puntos acumulados por compra de alimentos")
                .fecha(LocalDateTime.now())
                .usuario(usuarioMock)
                .build();
    }

    @Test
    @DisplayName("CP-REC-01: Agregar recompensa exitosamente a usuario")
    void agregarRecompensa_Exitoso() {
        when(usuarioRepository.findById(1L)).thenReturn(Optional.of(usuarioMock));
        when(recompensaRepository.save(any(Recompensa.class))).thenReturn(recompensaMock);

        Recompensa resultado = recompensaService.agregarRecompensa(1L, recompensaMock);

        assertThat(resultado).isNotNull();
        assertThat(resultado.getPuntos()).isEqualTo(150);
        assertThat(resultado.getUsuario()).isEqualTo(usuarioMock);
        verify(recompensaRepository, times(1)).save(recompensaMock);
    }

    @Test
    @DisplayName("CP-REC-02: Fallo al agregar recompensa si usuario no existe")
    void agregarRecompensa_UsuarioInexistente_LanzaExcepcion() {
        when(usuarioRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> recompensaService.agregarRecompensa(99L, recompensaMock))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Usuario no encontrado");

        verify(recompensaRepository, never()).save(any(Recompensa.class));
    }

    @Test
    @DisplayName("CP-REC-03: Obtener recompensa por ID")
    void obtenerRecompensaPorId_Exitoso() {
        when(recompensaRepository.findById(5L)).thenReturn(Optional.of(recompensaMock));

        Optional<Recompensa> resultado = recompensaService.obtenerRecompensaPorId(5L);

        assertThat(resultado).isPresent();
        assertThat(resultado.get().getId()).isEqualTo(5L);
    }

    @Test
    @DisplayName("CP-REC-04: Listar recompensas por usuario")
    void listarRecompensasPorUsuario_Exitoso() {
        when(recompensaRepository.findByUsuarioId(1L)).thenReturn(List.of(recompensaMock));

        List<Recompensa> lista = recompensaService.listarRecompensasPorUsuario(1L);

        assertThat(lista).hasSize(1);
    }

    @Test
    @DisplayName("CP-REC-05: Eliminar recompensa por ID")
    void eliminarRecompensa_Exitoso() {
        doNothing().when(recompensaRepository).deleteById(5L);

        recompensaService.eliminarRecompensa(5L);

        verify(recompensaRepository, times(1)).deleteById(5L);
    }
}
