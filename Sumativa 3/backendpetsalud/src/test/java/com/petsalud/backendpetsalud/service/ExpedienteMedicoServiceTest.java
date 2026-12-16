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

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("Pruebas TDD de Reglas de Negocio - ExpedienteMedicoService")
class ExpedienteMedicoServiceTest {

    @Mock
    private ExpedienteMedicoRepository expedienteMedicoRepository;

    @Mock
    private MascotaRepository mascotaRepository;

    @Mock
    private UsuarioRepository usuarioRepository;

    @InjectMocks
    private ExpedienteMedicoServiceImpl expedienteService;

    private Mascota mascota;
    private Usuario veterinario;

    @BeforeEach
    void setUp() {
        mascota = Mascota.builder().id(1L).nombre("Luna").build();
        veterinario = Usuario.builder().id(2L).nombre("Camila").rol(Rol.VETERINARIO).build();
    }

    @Test
    @DisplayName("CP-EXP-01: Crear ficha clínica completa con profesional VETERINARIO")
    void agregarRegistro_CompletoYVeterinario_GuardaConFecha() {
        ExpedienteMedico registro = ExpedienteMedico.builder()
                .descripcion("Control respiratorio")
                .diagnostico("Rinitis leve")
                .tratamiento("Antihistamínico por 5 días")
                .build();

        when(mascotaRepository.findById(1L)).thenReturn(Optional.of(mascota));
        when(usuarioRepository.findById(2L)).thenReturn(Optional.of(veterinario));
        when(expedienteMedicoRepository.save(any(ExpedienteMedico.class))).thenAnswer(inv -> inv.getArgument(0));

        ExpedienteMedico guardado = expedienteService.agregarRegistro(1L, 2L, registro);

        assertThat(guardado.getFecha()).isNotNull();
        assertThat(guardado.getMascota()).isEqualTo(mascota);
        assertThat(guardado.getVeterinario()).isEqualTo(veterinario);
    }

    @Test
    @DisplayName("CP-EXP-02: Rechazar expediente incompleto sin diagnóstico o tratamiento")
    void agregarRegistro_CamposIncompletos_LanzaExcepcion() {
        ExpedienteMedico incompleto = ExpedienteMedico.builder()
                .descripcion("Consulta")
                .diagnostico("")
                .tratamiento(null)
                .build();

        assertThatThrownBy(() -> expedienteService.agregarRegistro(1L, 2L, incompleto))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("descripción, diagnóstico y tratamiento completos");

        verify(expedienteMedicoRepository, never()).save(any());
    }

    @Test
    @DisplayName("CP-EXP-03: Rechazar creación de expediente si el autor no posee rol VETERINARIO")
    void agregarRegistro_AutorNoVeterinario_LanzaExcepcion() {
        Usuario admin = Usuario.builder().id(9L).rol(Rol.ADMIN).build();
        ExpedienteMedico completo = ExpedienteMedico.builder()
                .descripcion("Consulta")
                .diagnostico("Sano")
                .tratamiento("Control")
                .build();

        when(mascotaRepository.findById(1L)).thenReturn(Optional.of(mascota));
        when(usuarioRepository.findById(9L)).thenReturn(Optional.of(admin));

        assertThatThrownBy(() -> expedienteService.agregarRegistro(1L, 9L, completo))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("rol de veterinario");
    }
}
