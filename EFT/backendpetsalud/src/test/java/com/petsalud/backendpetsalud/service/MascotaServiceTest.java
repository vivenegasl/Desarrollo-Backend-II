package com.petsalud.backendpetsalud.service;

import com.petsalud.backendpetsalud.entity.Mascota;
import com.petsalud.backendpetsalud.entity.Rol;
import com.petsalud.backendpetsalud.entity.Usuario;
import com.petsalud.backendpetsalud.repository.MascotaRepository;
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
@DisplayName("Pruebas TDD de Reglas de Negocio - MascotaService")
class MascotaServiceTest {

    @Mock
    private MascotaRepository mascotaRepository;

    @Mock
    private UsuarioRepository usuarioRepository;

    @InjectMocks
    private MascotaServiceImpl mascotaService;

    @Test
    @DisplayName("CP-MAS-01: Registrar mascota válida vinculándola al propietario")
    void registrarMascota_Valida_AsignaPropietario() {
        Usuario propietario = Usuario.builder().id(1L).rol(Rol.CLIENTE).build();
        Mascota nueva = Mascota.builder().nombre("Toby").especie("Canino").raza("Beagle").build();

        when(usuarioRepository.findById(1L)).thenReturn(Optional.of(propietario));
        when(mascotaRepository.save(any(Mascota.class))).thenAnswer(inv -> inv.getArgument(0));

        Mascota guardada = mascotaService.registrarMascota(nueva, 1L);

        assertThat(guardada.getPropietario()).isEqualTo(propietario);
        assertThat(guardada.getNombre()).isEqualTo("Toby");
    }

    @Test
    @DisplayName("CP-MAS-02: Rechazar registro de mascota sin nombre o especie obligatorios")
    void registrarMascota_SinNombreOEspecie_LanzaExcepcion() {
        Mascota incompleta = Mascota.builder().nombre("").especie(null).build();

        assertThatThrownBy(() -> mascotaService.registrarMascota(incompleta, 1L))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("nombre y especie obligatorios");

        verify(mascotaRepository, never()).save(any());
    }
}
