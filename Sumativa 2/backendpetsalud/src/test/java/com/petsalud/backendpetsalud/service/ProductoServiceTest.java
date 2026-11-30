package com.petsalud.backendpetsalud.service;

import com.petsalud.backendpetsalud.entity.Producto;
import com.petsalud.backendpetsalud.repository.ProductoRepository;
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
@DisplayName("Pruebas Unitarias - ProductoService")
class ProductoServiceTest {

    @Mock
    private ProductoRepository productoRepository;

    @InjectMocks
    private ProductoServiceImpl productoService;

    private Producto productoMock;

    @BeforeEach
    void setUp() {
        productoMock = Producto.builder()
                .id(1L)
                .nombre("Shampoo Medicado")
                .descripcion("Antiparasitario e hipoalergénico")
                .precio(new BigDecimal("9990"))
                .stock(15)
                .categoria("Medicamentos")
                .build();
    }

    @Test
    @DisplayName("CP-PROD-01: Agregar producto exitosamente con nombre único")
    void agregarProducto_Exitoso() {
        when(productoRepository.findByNombre("Shampoo Medicado")).thenReturn(Optional.empty());
        when(productoRepository.save(any(Producto.class))).thenReturn(productoMock);

        Producto resultado = productoService.agregarProducto(productoMock);

        assertThat(resultado).isNotNull();
        assertThat(resultado.getNombre()).isEqualTo("Shampoo Medicado");
        verify(productoRepository, times(1)).save(productoMock);
    }

    @Test
    @DisplayName("CP-PROD-02: Fallo al agregar producto si el nombre ya existe")
    void agregarProducto_YaExiste_LanzaExcepcion() {
        when(productoRepository.findByNombre("Shampoo Medicado")).thenReturn(Optional.of(productoMock));

        assertThatThrownBy(() -> productoService.agregarProducto(productoMock))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("El producto ya existe");

        verify(productoRepository, never()).save(any(Producto.class));
    }

    @Test
    @DisplayName("CP-PROD-03: Obtener producto por ID existente")
    void obtenerProductoPorId_Existente() {
        when(productoRepository.findById(1L)).thenReturn(Optional.of(productoMock));

        Optional<Producto> resultado = productoService.obtenerProductoPorId(1L);

        assertThat(resultado).isPresent();
        assertThat(resultado.get().getId()).isEqualTo(1L);
    }

    @Test
    @DisplayName("CP-PROD-04: Obtener producto por ID inexistente")
    void obtenerProductoPorId_Inexistente() {
        when(productoRepository.findById(99L)).thenReturn(Optional.empty());

        Optional<Producto> resultado = productoService.obtenerProductoPorId(99L);

        assertThat(resultado).isEmpty();
    }

    @Test
    @DisplayName("CP-PROD-05: Actualizar datos de producto existente")
    void actualizarProducto_Exitoso() {
        Producto datosActualizados = Producto.builder()
                .nombre("Shampoo Medicado Plus")
                .descripcion("Fórmula mejorada")
                .precio(new BigDecimal("11990"))
                .stock(20)
                .categoria("Medicamentos")
                .build();

        when(productoRepository.findById(1L)).thenReturn(Optional.of(productoMock));
        when(productoRepository.save(any(Producto.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Producto resultado = productoService.actualizarProducto(1L, datosActualizados);

        assertThat(resultado).isNotNull();
        assertThat(resultado.getNombre()).isEqualTo("Shampoo Medicado Plus");
        assertThat(resultado.getStock()).isEqualTo(20);
        verify(productoRepository, times(1)).save(productoMock);
    }

    @Test
    @DisplayName("CP-PROD-06: Fallo al actualizar producto inexistente")
    void actualizarProducto_Inexistente_LanzaExcepcion() {
        when(productoRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> productoService.actualizarProducto(99L, productoMock))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Producto no encontrado");

        verify(productoRepository, never()).save(any(Producto.class));
    }

    @Test
    @DisplayName("CP-PROD-07: Eliminar producto por ID")
    void eliminarProducto_Exitoso() {
        doNothing().when(productoRepository).deleteById(1L);

        productoService.eliminarProducto(1L);

        verify(productoRepository, times(1)).deleteById(1L);
    }

    @Test
    @DisplayName("CP-PROD-08: Listar todos los productos")
    void listarProductos_Exitoso() {
        when(productoRepository.findAll()).thenReturn(List.of(productoMock));

        List<Producto> productos = productoService.listarProductos();

        assertThat(productos).hasSize(1);
    }

    @Test
    @DisplayName("CP-PROD-09: Listar productos por categoría")
    void listarProductosPorCategoria_Exitoso() {
        when(productoRepository.findByCategoria("Medicamentos")).thenReturn(List.of(productoMock));

        List<Producto> productos = productoService.listarProductosPorCategoria("Medicamentos");

        assertThat(productos).hasSize(1);
    }

    @Test
    @DisplayName("CP-PROD-10: Listar productos con stock bajo")
    void listarProductosConStockBajo_Exitoso() {
        when(productoRepository.findByStockLessThan(5)).thenReturn(List.of(productoMock));

        List<Producto> productos = productoService.listarProductosConStockBajo(5);

        assertThat(productos).hasSize(1);
    }
}
