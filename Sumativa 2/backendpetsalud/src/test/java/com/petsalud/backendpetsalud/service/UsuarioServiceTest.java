package com.petsalud.backendpetsalud.service;

import com.petsalud.backendpetsalud.entity.Rol;
import com.petsalud.backendpetsalud.entity.Usuario;
import com.petsalud.backendpetsalud.repository.UsuarioRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("Pruebas Unitarias - UsuarioService")
class UsuarioServiceTest {

    @Mock
    private UsuarioRepository usuarioRepository;

    @InjectMocks
    private UsuarioServiceImpl usuarioService;

    private Usuario usuarioMock;

    @BeforeEach
    void setUp() {
        usuarioMock = Usuario.builder()
                .id(1L)
                .nombre("Juan")
                .apellido("Pérez")
                .email("juan.perez@petsalud.cl")
                .password("$2a$12$eX4mpleH4shEncryptedPassw0rd")
                .telefono("+56911223344")
                .direccion("Av. Providencia 1234, Santiago")
                .rol(Rol.CLIENTE)
                .build();
    }

    @Test
    @DisplayName("CP-USU-01: Registrar nuevo usuario con correo único exitosamente (Camino Feliz)")
    void registrarUsuario_Exitoso() {
        // Given
        Usuario nuevo = Usuario.builder()
                .nombre("Juan")
                .apellido("Pérez")
                .email("juan.perez@petsalud.cl")
                .password("Secreta123!")
                .rol(Rol.CLIENTE)
                .build();

        when(usuarioRepository.findByEmail("juan.perez@petsalud.cl")).thenReturn(Optional.empty());
        when(usuarioRepository.save(any(Usuario.class))).thenAnswer(invocation -> {
            Usuario u = invocation.getArgument(0);
            u.setId(1L);
            return u;
        });

        // When
        Usuario registrado = usuarioService.registrarUsuario(nuevo);

        // Then
        assertThat(registrado).isNotNull();
        assertThat(registrado.getId()).isEqualTo(1L);
        assertThat(registrado.getEmail()).isEqualTo("juan.perez@petsalud.cl");
        verify(usuarioRepository, times(1)).save(nuevo);
    }

    @Test
    @DisplayName("CP-USU-02: Fallo al registrar usuario con email duplicado (Excepción de Control)")
    void registrarUsuario_EmailDuplicado_LanzaExcepcion() {
        // Given
        when(usuarioRepository.findByEmail("juan.perez@petsalud.cl")).thenReturn(Optional.of(usuarioMock));

        // When / Then
        assertThatThrownBy(() -> usuarioService.registrarUsuario(usuarioMock))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("El email ya está registrado");

        verify(usuarioRepository, never()).save(any(Usuario.class));
    }

    @Test
    @DisplayName("CP-USU-03: Obtener usuario por ID existente (Camino Feliz)")
    void obtenerUsuarioPorId_Existente_RetornaUsuario() {
        // Given
        when(usuarioRepository.findById(1L)).thenReturn(Optional.of(usuarioMock));

        // When
        Optional<Usuario> resultado = usuarioService.obtenerUsuarioPorId(1L);

        // Then
        assertThat(resultado).isPresent();
        assertThat(resultado.get().getId()).isEqualTo(1L);
        assertThat(resultado.get().getEmail()).isEqualTo("juan.perez@petsalud.cl");
    }

    @Test
    @DisplayName("CP-USU-04: Obtener usuario por email existente (Camino Feliz)")
    void obtenerUsuarioPorEmail_Existente_RetornaUsuario() {
        // Given
        when(usuarioRepository.findByEmail("juan.perez@petsalud.cl")).thenReturn(Optional.of(usuarioMock));

        // When
        Optional<Usuario> resultado = usuarioService.obtenerUsuarioPorEmail("juan.perez@petsalud.cl");

        // Then
        assertThat(resultado).isPresent();
        assertThat(resultado.get().getNombre()).isEqualTo("Juan");
    }

    @Test
    @DisplayName("CP-USU-05: Actualizar datos de usuario existente preservando credenciales (Camino Feliz)")
    void actualizarUsuario_Exitoso() {
        // Given
        Usuario actualizacion = Usuario.builder()
                .nombre("Juan Carlos")
                .apellido("Pérez González")
                .telefono("+56999887766")
                .direccion("Nueva Providencia 4567")
                .build();

        when(usuarioRepository.findById(1L)).thenReturn(Optional.of(usuarioMock));
        when(usuarioRepository.save(any(Usuario.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // When
        Usuario actualizado = usuarioService.actualizarUsuario(1L, actualizacion);

        // Then
        assertThat(actualizado).isNotNull();
        assertThat(actualizado.getNombre()).isEqualTo("Juan Carlos");
        assertThat(actualizado.getApellido()).isEqualTo("Pérez González");
        assertThat(actualizado.getTelefono()).isEqualTo("+56999887766");
        // Asegura que no se altere la contraseña ni el email original
        assertThat(actualizado.getEmail()).isEqualTo("juan.perez@petsalud.cl");
        assertThat(actualizado.getPassword()).isEqualTo("$2a$12$eX4mpleH4shEncryptedPassw0rd");
        verify(usuarioRepository, times(1)).save(usuarioMock);
    }

    @Test
    @DisplayName("CP-USU-06: Fallo al actualizar usuario inexistente (Excepción de Control)")
    void actualizarUsuario_Inexistente_LanzaExcepcion() {
        // Given
        Usuario datos = Usuario.builder().nombre("Carlos").build();
        when(usuarioRepository.findById(999L)).thenReturn(Optional.empty());

        // When / Then
        assertThatThrownBy(() -> usuarioService.actualizarUsuario(999L, datos))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Usuario no encontrado");

        verify(usuarioRepository, never()).save(any(Usuario.class));
    }

    @Test
    @DisplayName("CP-USU-07: Eliminar usuario por ID (Camino Feliz)")
    void eliminarUsuario_InvocacionCorrecta() {
        // Given
        doNothing().when(usuarioRepository).deleteById(1L);

        // When
        usuarioService.eliminarUsuario(1L);

        // Then
        verify(usuarioRepository, times(1)).deleteById(1L);
    }

    @Test
    @DisplayName("CP-USU-08: Listar todos los usuarios del sistema (Camino Feliz)")
    void listarUsuarios_RetornaLista() {
        // Given
        when(usuarioRepository.findAll()).thenReturn(List.of(usuarioMock));

        // When
        List<Usuario> usuarios = usuarioService.listarUsuarios();

        // Then
        assertThat(usuarios).hasSize(1);
        assertThat(usuarios.get(0).getEmail()).isEqualTo("juan.perez@petsalud.cl");
    }
}
