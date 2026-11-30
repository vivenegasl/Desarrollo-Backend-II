package com.petsalud.backendpetsalud.service;

import com.petsalud.backendpetsalud.entity.Producto;
import com.petsalud.backendpetsalud.entity.Rol;
import com.petsalud.backendpetsalud.entity.Usuario;
import com.petsalud.backendpetsalud.entity.Venta;
import com.petsalud.backendpetsalud.repository.ProductoRepository;
import com.petsalud.backendpetsalud.repository.UsuarioRepository;
import com.petsalud.backendpetsalud.repository.VentaRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("Pruebas Unitarias - VentaService")
class VentaServiceTest {

    @Mock
    private VentaRepository ventaRepository;

    @Mock
    private UsuarioRepository usuarioRepository;

    @Mock
    private ProductoRepository productoRepository;

    @InjectMocks
    private VentaServiceImpl ventaService;

    private Usuario clienteMock;
    private Producto producto1;
    private Producto producto2;
    private Venta ventaMock;

    @BeforeEach
    void setUp() {
        clienteMock = Usuario.builder()
                .id(1L)
                .nombre("Andrea")
                .apellido("Silva")
                .email("andrea.silva@petsalud.cl")
                .rol(Rol.CLIENTE)
                .build();

        producto1 = Producto.builder()
                .id(101L)
                .nombre("Alimento Premium Perro 15kg")
                .precio(new BigDecimal("45990"))
                .stock(10)
                .categoria("Alimentos")
                .build();

        producto2 = Producto.builder()
                .id(102L)
                .nombre("Antiparasitario Canino")
                .precio(new BigDecimal("12990"))
                .stock(5)
                .categoria("Medicamentos")
                .build();

        ventaMock = Venta.builder()
                .id(50L)
                .usuario(clienteMock)
                .productos(List.of(producto1, producto2))
                .total(new BigDecimal("58980"))
                .fecha(LocalDateTime.now())
                .build();
    }

    @Test
    @DisplayName("CP-VEN-01: Realizar venta exitosa calculando total y decrementando stock (Camino Feliz)")
    void realizarVenta_Exitoso() {
        // Given
        List<Long> ids = List.of(101L, 102L);
        when(usuarioRepository.findById(1L)).thenReturn(Optional.of(clienteMock));
        when(productoRepository.findAllById(ids)).thenReturn(new ArrayList<>(List.of(producto1, producto2)));
        when(productoRepository.save(any(Producto.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(ventaRepository.save(any(Venta.class))).thenAnswer(invocation -> {
            Venta v = invocation.getArgument(0);
            v.setId(50L);
            return v;
        });

        // When
        Venta resultado = ventaService.realizarVenta(1L, ids);

        // Then
        assertThat(resultado).isNotNull();
        assertThat(resultado.getTotal()).isEqualByComparingTo(new BigDecimal("58980"));
        assertThat(resultado.getUsuario()).isEqualTo(clienteMock);
        assertThat(producto1.getStock()).isEqualTo(9); // 10 - 1
        assertThat(producto2.getStock()).isEqualTo(4); // 5 - 1
        verify(productoRepository, times(2)).save(any(Producto.class));
        verify(ventaRepository, times(1)).save(any(Venta.class));
    }

    @Test
    @DisplayName("CP-VEN-02: Fallo al realizar venta con usuario inexistente (Excepción de Control)")
    void realizarVenta_UsuarioInexistente_LanzaExcepcion() {
        // Given
        when(usuarioRepository.findById(999L)).thenReturn(Optional.empty());

        // When / Then
        assertThatThrownBy(() -> ventaService.realizarVenta(999L, List.of(101L)))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Usuario no encontrado");

        verify(productoRepository, never()).findAllById(any());
        verify(ventaRepository, never()).save(any(Venta.class));
    }

    @Test
    @DisplayName("CP-VEN-03: Fallo al realizar venta si algunos productos no son encontrados (Excepción de Control)")
    void realizarVenta_ProductosNoEncontrados_LanzaExcepcion() {
        // Given
        List<Long> idsSolicitados = List.of(101L, 999L);
        when(usuarioRepository.findById(1L)).thenReturn(Optional.of(clienteMock));
        when(productoRepository.findAllById(idsSolicitados)).thenReturn(List.of(producto1)); // Sólo encontró 1

        // When / Then
        assertThatThrownBy(() -> ventaService.realizarVenta(1L, idsSolicitados))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Algunos productos no fueron encontrados");

        verify(ventaRepository, never()).save(any(Venta.class));
    }

    @Test
    @DisplayName("CP-VEN-04: Fallo al realizar venta si un producto no tiene stock disponible (Caso Borde)")
    void realizarVenta_SinStock_LanzaExcepcion() {
        // Given
        producto2.setStock(0); // Agotado
        List<Long> ids = List.of(101L, 102L);

        when(usuarioRepository.findById(1L)).thenReturn(Optional.of(clienteMock));
        when(productoRepository.findAllById(ids)).thenReturn(List.of(producto1, producto2));

        // When / Then
        assertThatThrownBy(() -> ventaService.realizarVenta(1L, ids))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("no tiene stock disponible");

        verify(ventaRepository, never()).save(any(Venta.class));
    }

    @Test
    @DisplayName("CP-VEN-05: Obtener venta por ID existente (Camino Feliz)")
    void obtenerVentaPorId_Existente_RetornaVenta() {
        // Given
        when(ventaRepository.findById(50L)).thenReturn(Optional.of(ventaMock));

        // When
        Optional<Venta> resultado = ventaService.obtenerVentaPorId(50L);

        // Then
        assertThat(resultado).isPresent();
        assertThat(resultado.get().getId()).isEqualTo(50L);
        assertThat(resultado.get().getTotal()).isEqualByComparingTo(new BigDecimal("58980"));
    }

    @Test
    @DisplayName("CP-VEN-06: Obtener venta por ID inexistente (Caso Borde)")
    void obtenerVentaPorId_Inexistente_RetornaVacio() {
        // Given
        when(ventaRepository.findById(999L)).thenReturn(Optional.empty());

        // When
        Optional<Venta> resultado = ventaService.obtenerVentaPorId(999L);

        // Then
        assertThat(resultado).isEmpty();
    }

    @Test
    @DisplayName("CP-VEN-07: Listar ventas por ID de usuario (Camino Feliz)")
    void listarVentasPorUsuario_RetornaLista() {
        // Given
        when(ventaRepository.findByUsuarioId(1L)).thenReturn(List.of(ventaMock));

        // When
        List<Venta> ventas = ventaService.listarVentasPorUsuario(1L);

        // Then
        assertThat(ventas).hasSize(1);
        assertThat(ventas.get(0).getUsuario().getId()).isEqualTo(1L);
    }

    @Test
    @DisplayName("CP-VEN-08: Listar todas las ventas del sistema (Camino Feliz)")
    void listarTodasLasVentas_RetornaLista() {
        // Given
        when(ventaRepository.findAll()).thenReturn(List.of(ventaMock));

        // When
        List<Venta> ventas = ventaService.listarTodasLasVentas();

        // Then
        assertThat(ventas).hasSize(1);
    }
}
