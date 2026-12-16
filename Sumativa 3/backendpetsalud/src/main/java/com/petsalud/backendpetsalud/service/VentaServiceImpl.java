package com.petsalud.backendpetsalud.service;

import com.petsalud.backendpetsalud.entity.Producto;
import com.petsalud.backendpetsalud.entity.Recompensa;
import com.petsalud.backendpetsalud.entity.Usuario;
import com.petsalud.backendpetsalud.entity.Venta;
import com.petsalud.backendpetsalud.repository.ProductoRepository;
import com.petsalud.backendpetsalud.repository.RecompensaRepository;
import com.petsalud.backendpetsalud.repository.UsuarioRepository;
import com.petsalud.backendpetsalud.repository.VentaRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class VentaServiceImpl implements VentaService {

    @Autowired
    private VentaRepository ventaRepository;

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private ProductoRepository productoRepository;

    @Autowired
    private RecompensaRepository recompensaRepository;

    @Override
    @Transactional
    public Venta realizarVenta(Long usuarioId, List<Long> productosIds) {
        if (productosIds == null || productosIds.isEmpty()) {
            throw new IllegalArgumentException("La venta debe incluir al menos un producto");
        }

        Usuario usuario = usuarioRepository.findById(usuarioId)
                .orElseThrow(() -> new IllegalArgumentException("Usuario no encontrado"));

        Map<Long, Long> cantidadesPorId = productosIds.stream()
                .collect(Collectors.groupingBy(id -> id, LinkedHashMap::new, Collectors.counting()));

        List<Producto> encontrados = productoRepository.findAllById(cantidadesPorId.keySet());
        if (encontrados.size() != cantidadesPorId.size()) {
            throw new IllegalArgumentException("Algunos productos no fueron encontrados");
        }

        Map<Long, Producto> mapaProductos = encontrados.stream()
                .collect(Collectors.toMap(Producto::getId, p -> p));

        BigDecimal total = BigDecimal.ZERO;
        List<Producto> productosComprados = new ArrayList<>();

        for (Map.Entry<Long, Long> entry : cantidadesPorId.entrySet()) {
            Producto producto = mapaProductos.get(entry.getKey());
            int cantidadSolicitada = entry.getValue().intValue();
            if (producto.getStock() == null || producto.getStock() < cantidadSolicitada) {
                throw new IllegalArgumentException("El producto " + producto.getNombre() + " no tiene stock disponible");
            }
            producto.setStock(producto.getStock() - cantidadSolicitada);
            productoRepository.save(producto);

            total = total.add(producto.getPrecio().multiply(BigDecimal.valueOf(cantidadSolicitada)));
            for (int i = 0; i < cantidadSolicitada; i++) {
                productosComprados.add(producto);
            }
        }

        Venta venta = Venta.builder()
                .usuario(usuario)
                .productos(productosComprados)
                .total(total)
                .fecha(LocalDateTime.now())
                .build();

        Venta ventaGuardada = ventaRepository.save(venta);

        // Programa de recompensas: 1 punto por cada $1.000 de compra
        int puntosGanados = total.divide(BigDecimal.valueOf(1000), 0, RoundingMode.DOWN).intValue();
        if (puntosGanados > 0 && recompensaRepository != null) {
            recompensaRepository.save(Recompensa.builder()
                    .usuario(usuario)
                    .puntos(puntosGanados)
                    .descripcion("Puntos acumulados por compra #" + ventaGuardada.getId())
                    .fecha(LocalDateTime.now())
                    .build());
        }

        return ventaGuardada;
    }

    @Override
    public Optional<Venta> obtenerVentaPorId(Long id) {
        return ventaRepository.findById(id);
    }

    @Override
    public List<Venta> listarVentasPorUsuario(Long usuarioId) {
        return ventaRepository.findByUsuarioId(usuarioId);
    }

    @Override
    public List<Venta> listarTodasLasVentas() {
        return ventaRepository.findAll();
    }
}
