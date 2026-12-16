package com.petsalud.backendpetsalud.service;

import com.petsalud.backendpetsalud.entity.Rol;
import com.petsalud.backendpetsalud.entity.Usuario;
import com.petsalud.backendpetsalud.repository.UsuarioRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("Pruebas TDD de Seguridad y Dominio - UsuarioService")
class UsuarioServiceTest {

    @Mock
    private UsuarioRepository usuarioRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private UsuarioServiceImpl usuarioService;

    @Test
    @DisplayName("CP-USU-01: Cifrar contraseña con BCrypt y asignar CLIENTE por defecto")
    void registrarUsuario_CifraPasswordYAsignaCliente() {
        Usuario nuevo = Usuario.builder().nombre("Ana").email("ana@petsalud.cl").password("Clave123!").build();
        when(usuarioRepository.findByEmail("ana@petsalud.cl")).thenReturn(Optional.empty());
        when(passwordEncoder.encode("Clave123!")).thenReturn("$2a$12$hashed");
        when(usuarioRepository.save(any(Usuario.class))).thenAnswer(inv -> inv.getArgument(0));

        Usuario guardado = usuarioService.registrarUsuario(nuevo);

        assertThat(guardado.getPassword()).isEqualTo("$2a$12$hashed");
        assertThat(guardado.getRol()).isEqualTo(Rol.CLIENTE);
    }

    @Test
    @DisplayName("CP-USU-02: Rechazar registro con email ya existente")
    void registrarUsuario_EmailDuplicado_LanzaExcepcion() {
        Usuario existente = Usuario.builder().email("ana@petsalud.cl").build();
        when(usuarioRepository.findByEmail("ana@petsalud.cl")).thenReturn(Optional.of(existente));

        assertThatThrownBy(() -> usuarioService.registrarUsuario(existente))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("email ya está registrado");
    }
}
