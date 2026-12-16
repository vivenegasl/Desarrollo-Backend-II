package com.petsalud.backendpetsalud.integration;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@DisplayName("Pruebas de Integración Real - Seguridad JWT, RBAC, OpenAPI y HATEOAS")
class SecurityOpenApiHateoasIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    private String loginAndGetToken(String email, String password) throws Exception {
        String body = String.format("{\"email\":\"%s\",\"password\":\"%s\"}", email, password);
        MvcResult result = mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").isNotEmpty())
                .andReturn();

        JsonNode json = objectMapper.readTree(result.getResponse().getContentAsString());
        return json.get("token").asText();
    }

    @Test
    @DisplayName("CP-INT-01: Acceso sin token a endpoint protegido retorna 401 Unauthorized")
    void accesoSinToken_Retorna401() throws Exception {
        mockMvc.perform(get("/api/citas"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.status").value(401));
    }

    @Test
    @DisplayName("CP-INT-02: RBAC real - CLIENTE recibe 403 Forbidden en expedientes y usuarios")
    void clienteEnRutasRestringidas_Retorna403() throws Exception {
        String clienteToken = loginAndGetToken("cliente@petsalud.cl", "Cliente123!");

        mockMvc.perform(get("/api/expedientes")
                        .header("Authorization", "Bearer " + clienteToken))
                .andExpect(status().isForbidden());

        mockMvc.perform(get("/api/usuarios")
                        .header("Authorization", "Bearer " + clienteToken))
                .andExpect(status().isForbidden());

        mockMvc.perform(get("/api/ventas")
                        .header("Authorization", "Bearer " + clienteToken))
                .andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("CP-INT-03: Prevención de escalamiento de privilegios en auto-registro público")
    void registroPublicoConRolAdmin_FuerzaRolCliente() throws Exception {
        String payload = """
                {
                  "nombre": "Test",
                  "apellido": "Seguridad",
                  "email": "test.escalamiento@petsalud.cl",
                  "password": "Password123!",
                  "rol": "ADMIN"
                }
                """;

        mockMvc.perform(post("/api/usuarios/registro")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(payload))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.rol").value("CLIENTE"))
                .andExpect(jsonPath("$.password").doesNotExist())
                .andExpect(jsonPath("$._links.self.href").exists());
    }

    @Test
    @DisplayName("CP-INT-04: Endpoints principales retornan enlaces dinámicos HATEOAS (_links)")
    void endpointsPrincipales_RetornanEnlacesHateoas() throws Exception {
        String vetToken = loginAndGetToken("veterinario@petsalud.cl", "Vet123!");
        String adminToken = loginAndGetToken("admin@petsalud.cl", "Admin123!");

        mockMvc.perform(get("/api/citas/1")
                        .header("Authorization", "Bearer " + vetToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$._links.self.href").value(containsString("/api/citas/1")))
                .andExpect(jsonPath("$._links.mascota.href").value(containsString("/api/mascotas/")))
                .andExpect(jsonPath("$._links.expedientes-mascota.href").value(containsString("/api/expedientes/mascota/")));

        mockMvc.perform(get("/api/expedientes")
                        .header("Authorization", "Bearer " + vetToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$._links.self.href").value(containsString("/api/expedientes")))
                .andExpect(jsonPath("$._embedded.expedienteMedicoList[0]._links.mascota.href").exists());

        mockMvc.perform(get("/api/mascotas/1")
                        .header("Authorization", "Bearer " + vetToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$._links.citas.href").exists())
                .andExpect(jsonPath("$._links.expedientes-medicos.href").exists());

        mockMvc.perform(get("/api/ventas")
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$._links.self.href").value(containsString("/api/ventas")));

        mockMvc.perform(get("/api/productos"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$._embedded.productoList[0]._links.self.href").exists());
    }

    @Test
    @DisplayName("CP-INT-05: Flujo E2E cita -> conflicto horario 409 -> cancelación lógica sin borrar")
    void flujoCita_ConflictoYCancelacionLogica() throws Exception {
        String clienteToken = loginAndGetToken("cliente@petsalud.cl", "Cliente123!");

        MvcResult created = mockMvc.perform(post("/api/citas")
                        .header("Authorization", "Bearer " + clienteToken)
                        .param("mascotaId", "1")
                        .param("veterinarioId", "2")
                        .param("fechaHora", "2027-01-15T15:00:00")
                        .param("motivo", "Control dental"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.estado").value("Agendada"))
                .andExpect(jsonPath("$._links.cancelar.href").exists())
                .andReturn();

        Long citaId = objectMapper.readTree(created.getResponse().getContentAsString()).get("id").asLong();

        // Intentar doble reserva en el mismo horario debe retornar 409 Conflict
        mockMvc.perform(post("/api/citas")
                        .header("Authorization", "Bearer " + clienteToken)
                        .param("mascotaId", "2")
                        .param("veterinarioId", "2")
                        .param("fechaHora", "2027-01-15T15:00:00")
                        .param("motivo", "Choque de agenda"))
                .andExpect(status().isConflict());

        // Cancelar cambia estado a Cancelada preservando el registro
        mockMvc.perform(delete("/api/citas/" + citaId)
                        .header("Authorization", "Bearer " + clienteToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.estado").value("Cancelada"));

        mockMvc.perform(get("/api/citas/" + citaId)
                        .header("Authorization", "Bearer " + clienteToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.estado").value("Cancelada"));
    }

    @Test
    @DisplayName("CP-INT-06: Especificación OpenAPI (/v3/api-docs) y Swagger UI disponibles y consistentes")
    void openApiYSwaggerUi_DisponiblesYCompletos() throws Exception {
        MvcResult apiDocs = mockMvc.perform(get("/v3/api-docs"))
                .andExpect(status().isOk())
                .andReturn();

        String jsonSpec = apiDocs.getResponse().getContentAsString();
        assertThat(jsonSpec).contains("\"openapi\":\"3.");
        assertThat(jsonSpec).contains("/api/citas");
        assertThat(jsonSpec).contains("/api/expedientes");
        assertThat(jsonSpec).contains("/api/ventas");
        assertThat(jsonSpec).contains("/api/mascotas");
        assertThat(jsonSpec).contains("/api/productos");
        assertThat(jsonSpec).contains("/api/recompensas");
        assertThat(jsonSpec).contains("bearerAuth");

        mockMvc.perform(get("/swagger-ui/index.html"))
                .andExpect(status().isOk());
    }

    @Test
    @DisplayName("CP-INT-07: Autenticación - Login inválido retorna 401 y register crea CLIENTE con JWT")
    void authLoginInvalidoYRegister_ComportamientoEsperado() throws Exception {
        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"cliente@petsalud.cl\",\"password\":\"Incorrecta!\"}"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.status").value(401));

        String registerPayload = """
                {
                  "nombre": "María",
                  "apellido": "López",
                  "email": "maria.lopez@petsalud.cl",
                  "password": "Password123!"
                }
                """;

        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(registerPayload))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.token").isNotEmpty())
                .andExpect(jsonPath("$.rol").value("CLIENTE"));
    }

    @Test
    @DisplayName("CP-INT-08: Flujo E2E Venta transaccional -> puntos de recompensa + HATEOAS + rollback stock")
    void flujoVenta_TransaccionalYRutasHateoas() throws Exception {
        String clienteToken = loginAndGetToken("cliente@petsalud.cl", "Cliente123!");

        // Venta exitosa de 1 unidad de producto ID 2 ($22.500 -> 22 puntos)
        mockMvc.perform(post("/api/ventas")
                        .header("Authorization", "Bearer " + clienteToken)
                        .param("usuarioId", "1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("[2]"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.total").value(22500))
                .andExpect(jsonPath("$._links.self.href").exists())
                .andExpect(jsonPath("$._links.recompensas-cliente.href").exists());

        // Rollback si se solicita más stock del disponible (producto 3 tiene stock = 3, pedimos 4)
        mockMvc.perform(post("/api/ventas")
                        .header("Authorization", "Bearer " + clienteToken)
                        .param("usuarioId", "1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("[3,3,3,3]"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value(containsString("no tiene stock disponible")));

        // Verificar recompensas y notificaciones con HATEOAS
        mockMvc.perform(get("/api/recompensas/usuario/1")
                        .header("Authorization", "Bearer " + clienteToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$._embedded.recompensaList[0]._links.self.href").exists());

        mockMvc.perform(get("/api/notificaciones/usuario/1/no-leidas")
                        .header("Authorization", "Bearer " + clienteToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$._embedded.notificacionList[0]._links.marcar-leida.href").exists());
    }

    @Test
    @DisplayName("CP-INT-09: Flujo Expediente Médico (RBAC 403/201 + validación campos) y estado inválido de cita")
    void flujoExpedienteYEstadoInvalidoCita() throws Exception {
        String clienteToken = loginAndGetToken("cliente@petsalud.cl", "Cliente123!");
        String vetToken = loginAndGetToken("veterinario@petsalud.cl", "Vet123!");

        String expValido = """
                {
                  "descripcion": "Revisión post vacuna",
                  "diagnostico": "Sin reacciones adversas",
                  "tratamiento": "Observación domiciliaria 24h"
                }
                """;

        // CLIENTE no puede crear expedientes -> 403
        mockMvc.perform(post("/api/expedientes")
                        .header("Authorization", "Bearer " + clienteToken)
                        .param("mascotaId", "1")
                        .param("veterinarioId", "2")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(expValido))
                .andExpect(status().isForbidden());

        // VETERINARIO con expediente incompleto -> 400
        mockMvc.perform(post("/api/expedientes")
                        .header("Authorization", "Bearer " + vetToken)
                        .param("mascotaId", "1")
                        .param("veterinarioId", "2")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"descripcion\":\"Solo nota\"}"))
                .andExpect(status().isBadRequest());

        // VETERINARIO con expediente completo -> 201 + HATEOAS
        mockMvc.perform(post("/api/expedientes")
                        .header("Authorization", "Bearer " + vetToken)
                        .param("mascotaId", "1")
                        .param("veterinarioId", "2")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(expValido))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$._links.mascota.href").exists())
                .andExpect(jsonPath("$._links.citas-mascota.href").exists());

        // Estado inválido de cita ("Perdida") -> 400
        mockMvc.perform(put("/api/citas/1/estado")
                        .header("Authorization", "Bearer " + vetToken)
                        .param("estado", "Perdida"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value(containsString("Estado de cita inválido")));
    }

    @Test
    @DisplayName("CP-INT-10: RBAC Inventario (403 CLIENTE / 201 VETERINARIO) y alerta de stock bajo")
    void flujoInventario_RbacYStockBajo() throws Exception {
        String clienteToken = loginAndGetToken("cliente@petsalud.cl", "Cliente123!");
        String vetToken = loginAndGetToken("veterinario@petsalud.cl", "Vet123!");

        String nuevoProducto = """
                {
                  "nombre": "Collar Seresto Perros",
                  "descripcion": "Protección antipulgas 8 meses",
                  "precio": 38990,
                  "stock": 12,
                  "categoria": "Medicamentos"
                }
                """;

        mockMvc.perform(post("/api/productos")
                        .header("Authorization", "Bearer " + clienteToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(nuevoProducto))
                .andExpect(status().isForbidden());

        mockMvc.perform(post("/api/productos")
                        .header("Authorization", "Bearer " + vetToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(nuevoProducto))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$._links.self.href").exists());

        mockMvc.perform(get("/api/productos/stock-bajo")
                        .header("Authorization", "Bearer " + vetToken)
                        .param("cantidad", "5"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$._embedded.productoList[0].stock").value(3));
    }

    @Test
    @DisplayName("CP-INT-11: Token JWT manipulado retorna 401 y ciclo completo de notificación HATEOAS")
    void tokenManipuladoYNotificaciones() throws Exception {
        String clienteToken = loginAndGetToken("cliente@petsalud.cl", "Cliente123!");

        mockMvc.perform(get("/api/citas")
                        .header("Authorization", "Bearer token.invalido.firmado"))
                .andExpect(status().isUnauthorized());

        MvcResult creada = mockMvc.perform(post("/api/notificaciones/usuario/1")
                        .header("Authorization", "Bearer " + clienteToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"mensaje\":\"Vacuna disponible\",\"tipo\":\"Recordatorio\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$._links.marcar-leida.href").exists())
                .andReturn();

        Long notifId = objectMapper.readTree(creada.getResponse().getContentAsString()).get("id").asLong();

        mockMvc.perform(put("/api/notificaciones/" + notifId + "/leida")
                        .header("Authorization", "Bearer " + clienteToken))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/notificaciones/" + notifId)
                        .header("Authorization", "Bearer " + clienteToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.leida").value(true))
                .andExpect(jsonPath("$._links.marcar-leida").doesNotExist());
    }
}
