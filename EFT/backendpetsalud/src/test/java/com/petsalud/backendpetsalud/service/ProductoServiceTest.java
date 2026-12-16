package com.petsalud.backendpetsalud.service;

import com.petsalud.backendpetsalud.entity.Producto;
import com.petsalud.backendpetsalud.repository.ProductoRepository;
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
@DisplayName("Pruebas TDD de Reglas de Negocio - ProductoService")
class ProductoServiceTest {

    @Mock
    private ProductoRepository productoRepository;

    @InjectMocks
    private ProductoServiceImpl productoService;

    @Test
    @DisplayName("CP-PROD-01: Rechazar creación de producto con nombre duplicado")
    void agregarProducto_Duplicado_LanzaExcepcion() {
        Producto existente = Producto.builder().id(1L).nombre("Bravecto").build();
        when(productoRepository.findByNombre("Bravecto")).thenReturn(Optional.of(existente));

        assertThatThrownBy(() -> productoService.agregarProducto(existente))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("producto ya existe");

        verify(productoRepository, never()).save(any());
    }

    @Test
    @DisplayName("CP-PROD-02: Alertar productos con stock bajo el umbral crítico")
    void listarProductosConStockBajo_RetornaProductosCriticos() {
        Producto critico = Producto.builder().id(3L).nombre("Shampoo").stock(3).precio(new BigDecimal("12990")).build();
        when(productoRepository.findByStockLessThan(5)).thenReturn(List.of(critico));

        List<Producto> resultado = productoService.listarProductosConStockBajo(5);

        assertThat(resultado).hasSize(1);
        assertThat(resultado.get(0).getStock()).isLessThan(5);
    }

    @Test
    @DisplayName("CP-PROD-03: Rechazar actualización de producto inexistente")
    void actualizarProducto_Inexistente_LanzaExcepcion() {
        when(productoRepository.findById(999L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> productoService.actualizarProducto(999L, new Producto()))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Producto no encontrado");
    }
}
