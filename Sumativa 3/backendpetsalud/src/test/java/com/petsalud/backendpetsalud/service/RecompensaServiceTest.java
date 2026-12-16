package com.petsalud.backendpetsalud.service;

import com.petsalud.backendpetsalud.entity.Recompensa;
import com.petsalud.backendpetsalud.entity.Usuario;
import com.petsalud.backendpetsalud.repository.RecompensaRepository;
import com.petsalud.backendpetsalud.repository.UsuarioRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("Pruebas TDD de Reglas de Negocio - RecompensaService")
class RecompensaServiceTest {

    @Mock
    private RecompensaRepository recompensaRepository;

    @Mock
    private UsuarioRepository usuarioRepository;

    @InjectMocks
    private RecompensaServiceImpl recompensaService;

    @Test
    @DisplayName("CP-REC-01: Acreditar recompensa con puntaje positivo válido")
    void agregarRecompensa_PuntajePositivo_GuardaConFecha() {
        Usuario cliente = Usuario.builder().id(1L).build();
        Recompensa rec = Recompensa.builder().puntos(100).descripcion("Bono fidelidad").build();

        when(usuarioRepository.findById(1L)).thenReturn(Optional.of(cliente));
        when(recompensaRepository.save(any(Recompensa.class))).thenAnswer(inv -> inv.getArgument(0));

        Recompensa guardada = recompensaService.agregarRecompensa(1L, rec);

        assertThat(guardada.getFecha()).isNotNull();
        assertThat(guardada.getPuntos()).isEqualTo(100);
    }

    @Test
    @DisplayName("CP-REC-02: Rechazar recompensa con puntos nulos o no positivos")
    void agregarRecompensa_PuntosNoPositivos_LanzaExcepcion() {
        Recompensa invalida = Recompensa.builder().puntos(0).descripcion("Inválida").build();

        assertThatThrownBy(() -> recompensaService.agregarRecompensa(1L, invalida))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("puntos positiva");

        verify(recompensaRepository, never()).save(any());
    }
}
