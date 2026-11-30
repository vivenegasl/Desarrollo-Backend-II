package com.petsalud.backendpetsalud.service;

import com.petsalud.backendpetsalud.entity.Notificacion;
import com.petsalud.backendpetsalud.entity.Rol;
import com.petsalud.backendpetsalud.entity.Usuario;
import com.petsalud.backendpetsalud.repository.NotificacionRepository;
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
@DisplayName("Pruebas Unitarias - NotificacionService")
class NotificacionServiceTest {

    @Mock
    private NotificacionRepository notificacionRepository;

    @Mock
    private UsuarioRepository usuarioRepository;

    @InjectMocks
    private NotificacionServiceImpl notificacionService;

    private Usuario usuarioMock;
    private Notificacion notificacionMock;

    @BeforeEach
    void setUp() {
        usuarioMock = Usuario.builder()
                .id(1L)
                .nombre("Víctor")
                .email("victor@petsalud.cl")
                .rol(Rol.CLIENTE)
                .build();

        notificacionMock = Notificacion.builder()
                .id(10L)
                .mensaje("Recordatorio: Cita de Bobby mañana a las 10:00")
                .tipo("Recordatorio")
                .fecha(LocalDateTime.now())
                .leida(false)
                .usuario(usuarioMock)
                .build();
    }

    @Test
    @DisplayName("CP-NOT-01: Enviar notificación exitosamente a usuario existente")
    void enviarNotificacion_Exitoso() {
        when(usuarioRepository.findById(1L)).thenReturn(Optional.of(usuarioMock));
        when(notificacionRepository.save(any(Notificacion.class))).thenReturn(notificacionMock);

        Notificacion resultado = notificacionService.enviarNotificacion(1L, notificacionMock);

        assertThat(resultado).isNotNull();
        assertThat(resultado.getUsuario()).isEqualTo(usuarioMock);
        assertThat(resultado.getLeida()).isFalse();
        verify(notificacionRepository, times(1)).save(notificacionMock);
    }

    @Test
    @DisplayName("CP-NOT-02: Fallo al enviar notificación a usuario inexistente")
    void enviarNotificacion_UsuarioInexistente_LanzaExcepcion() {
        when(usuarioRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> notificacionService.enviarNotificacion(99L, notificacionMock))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Usuario no encontrado");

        verify(notificacionRepository, never()).save(any(Notificacion.class));
    }

    @Test
    @DisplayName("CP-NOT-03: Obtener notificación por ID existente")
    void obtenerNotificacionPorId_Existente() {
        when(notificacionRepository.findById(10L)).thenReturn(Optional.of(notificacionMock));

        Optional<Notificacion> resultado = notificacionService.obtenerNotificacionPorId(10L);

        assertThat(resultado).isPresent();
        assertThat(resultado.get().getId()).isEqualTo(10L);
    }

    @Test
    @DisplayName("CP-NOT-04: Listar todas las notificaciones por usuario")
    void listarNotificacionesPorUsuario_Exitoso() {
        when(notificacionRepository.findByUsuarioId(1L)).thenReturn(List.of(notificacionMock));

        List<Notificacion> lista = notificacionService.listarNotificacionesPorUsuario(1L);

        assertThat(lista).hasSize(1);
    }

    @Test
    @DisplayName("CP-NOT-05: Listar solo notificaciones no leídas por usuario")
    void listarNotificacionesNoLeidas_Exitoso() {
        when(notificacionRepository.findByLeidaFalseAndUsuarioId(1L)).thenReturn(List.of(notificacionMock));

        List<Notificacion> noLeidas = notificacionService.listarNotificacionesNoLeidas(1L);

        assertThat(noLeidas).hasSize(1);
        assertThat(noLeidas.get(0).getLeida()).isFalse();
    }

    @Test
    @DisplayName("CP-NOT-06: Marcar notificación como leída exitosamente")
    void marcarComoLeida_Exitoso() {
        when(notificacionRepository.findById(10L)).thenReturn(Optional.of(notificacionMock));
        when(notificacionRepository.save(any(Notificacion.class))).thenAnswer(invocation -> invocation.getArgument(0));

        notificacionService.marcarComoLeida(10L);

        assertThat(notificacionMock.getLeida()).isTrue();
        verify(notificacionRepository, times(1)).save(notificacionMock);
    }

    @Test
    @DisplayName("CP-NOT-07: Eliminar notificación por ID")
    void eliminarNotificacion_Exitoso() {
        doNothing().when(notificacionRepository).deleteById(10L);

        notificacionService.eliminarNotificacion(10L);

        verify(notificacionRepository, times(1)).deleteById(10L);
    }
}
