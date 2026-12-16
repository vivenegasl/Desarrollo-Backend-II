package com.petsalud.backendpetsalud.service;

import com.petsalud.backendpetsalud.entity.Producto;
import com.petsalud.backendpetsalud.entity.Recompensa;
import com.petsalud.backendpetsalud.entity.Rol;
import com.petsalud.backendpetsalud.entity.Usuario;
import com.petsalud.backendpetsalud.entity.Venta;
import com.petsalud.backendpetsalud.repository.ProductoRepository;
import com.petsalud.backendpetsalud.repository.RecompensaRepository;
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
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("Pruebas TDD de Reglas de Negocio - VentaService")
class VentaServiceTest {

    @Mock
    private VentaRepository ventaRepository;

    @Mock
    private UsuarioRepository usuarioRepository;

    @Mock
    private ProductoRepository productoRepository;

    @Mock
    private RecompensaRepository recompensaRepository;

    @InjectMocks
    private VentaServiceImpl ventaService;

    private Usuario cliente;
    private Producto alimento;

    @BeforeEach
    void setUp() {
        cliente = Usuario.builder().id(1L).nombre("Juan").rol(Rol.CLIENTE).build();
        alimento = Producto.builder().id(10L).nombre("Royal Canin").precio(new BigDecimal("25000")).stock(3).build();
    }

    @Test
    @DisplayName("CP-VEN-01: Venta con cantidad duplicada descuenta stock exacto y acumula puntos")
    void realizarVenta_UnidadesRepetidas_DescuentaStockYAcreditaPuntos() {
        when(usuarioRepository.findById(1L)).thenReturn(Optional.of(cliente));
        when(productoRepository.findAllById(any())).thenReturn(List.of(alimento));
        when(productoRepository.save(any(Producto.class))).thenAnswer(inv -> inv.getArgument(0));
        when(ventaRepository.save(any(Venta.class))).thenAnswer(inv -> {
            Venta v = inv.getArgument(0);
            v.setId(50L);
            return v;
        });

        Venta resultado = ventaService.realizarVenta(1L, List.of(10L, 10L));

        assertThat(resultado.getTotal()).isEqualByComparingTo("50000");
        assertThat(alimento.getStock()).isEqualTo(1); // 3 - 2 = 1
        verify(recompensaRepository).save(argThat(r -> r.getPuntos() == 50));
    }

    @Test
    @DisplayName("CP-VEN-02: Rechazar venta si la lista de productos está vacía")
    void realizarVenta_ListaVacia_LanzaExcepcion() {
        assertThatThrownBy(() -> ventaService.realizarVenta(1L, List.of()))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("al menos un producto");
    }

    @Test
    @DisplayName("CP-VEN-03: Rechazar venta si stock disponible es menor a cantidad solicitada")
    void realizarVenta_StockInsuficienteParaCantidad_LanzaExcepcion() {
        alimento.setStock(1);
        when(usuarioRepository.findById(1L)).thenReturn(Optional.of(cliente));
        when(productoRepository.findAllById(any())).thenReturn(List.of(alimento));

        assertThatThrownBy(() -> ventaService.realizarVenta(1L, List.of(10L, 10L)))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("no tiene stock disponible");

        verify(ventaRepository, never()).save(any());
    }
}
