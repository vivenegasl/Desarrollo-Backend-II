package com.petsalud.backendpetsalud.security;

import com.petsalud.backendpetsalud.security.jwt.JwtTokenProvider;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("Pruebas Criptográficas y de Seguridad - JwtTokenProvider")
class JwtTokenProviderTest {

    private JwtTokenProvider tokenProvider;

    @BeforeEach
    void setUp() {
        tokenProvider = new JwtTokenProvider(
                "ClaveSeguraDeDesarrolloLocalSoloParaPruebas1234567890",
                1800000L
        );
    }

    @Test
    @DisplayName("CP-JWT-01: Generar token válido y extraer subject, userId y rol correctamente")
    void generarYValidarToken_ExtraeClaims() {
        String token = tokenProvider.generateToken("vet@petsalud.cl", 2L, "Camila", "VETERINARIO");

        assertThat(tokenProvider.validateToken(token)).isTrue();
        assertThat(tokenProvider.getUsernameFromToken(token)).isEqualTo("vet@petsalud.cl");
        assertThat(tokenProvider.getUserIdFromToken(token)).isEqualTo(2L);
        assertThat(tokenProvider.getRolFromToken(token)).isEqualTo("VETERINARIO");
        assertThat(tokenProvider.getExpirationMs()).isEqualTo(1800000L);
    }

    @Test
    @DisplayName("CP-JWT-02: Rechazar token con firma alterada o secreto distinto")
    void validarToken_FirmaAlterada_RetornaFalse() {
        String token = tokenProvider.generateToken("cliente@petsalud.cl", 1L, "Juan", "CLIENTE");
        String alterado = token.substring(0, token.length() - 4) + "XXXX";

        assertThat(tokenProvider.validateToken(alterado)).isFalse();
    }

    @Test
    @DisplayName("CP-JWT-03: Rechazar token malformado, vacío o expirado")
    void validarToken_MalformadoOExpirado_RetornaFalse() {
        assertThat(tokenProvider.validateToken("no.es.jwt")).isFalse();
        assertThat(tokenProvider.validateToken("")).isFalse();

        JwtTokenProvider expiredProvider = new JwtTokenProvider(
                "ClaveSeguraDeDesarrolloLocalSoloParaPruebas1234567890",
                -1000L
        );
        String expirado = expiredProvider.generateToken("cliente@petsalud.cl", 1L, "Juan", "CLIENTE");
        assertThat(tokenProvider.validateToken(expirado)).isFalse();
    }
}
