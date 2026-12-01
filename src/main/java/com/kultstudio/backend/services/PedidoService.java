package com.kultstudio.backend.services;

import com.kultstudio.backend.dto.PedidoRequestDTO;
import com.kultstudio.backend.models.DetallePedido;
import com.kultstudio.backend.models.Pedido;
import com.kultstudio.backend.models.Producto;
import com.kultstudio.backend.repositories.PedidoRepository;
import com.kultstudio.backend.repositories.ProductoRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Service
public class PedidoService {

    @Autowired
    private PedidoRepository pedidoRepository;

    @Autowired
    private ProductoRepository productoRepository;

    private static final BigDecimal COSTO_ENVIO = new BigDecimal("12000.00");

    @Transactional
    public Pedido guardarPedido(PedidoRequestDTO request) {
        if (request == null || request.getItems() == null || request.getItems().isEmpty()) {
            throw new IllegalArgumentException("El pedido debe tener al menos un producto.");
        }

        Pedido pedido = new Pedido();
        pedido.setFecha(LocalDateTime.now());
        pedido.setEstado("PENDIENTE");

        BigDecimal subtotalPedido = BigDecimal.ZERO;
        for (PedidoRequestDTO.ItemPedidoDTO item : request.getItems()) {
            if (item == null || item.getIdProducto() == null) {
                throw new IllegalArgumentException("Cada producto del pedido debe tener un ID válido.");
            }

            int cantidad = item.getCantidad() != null ? item.getCantidad() : 1;
            if (cantidad <= 0) {
                throw new IllegalArgumentException("La cantidad debe ser mayor que cero.");
            }

            Producto producto = productoRepository.findById(item.getIdProducto())
                    .orElseThrow(() -> new IllegalArgumentException(
                            "No se encontró el producto con ID " + item.getIdProducto() + "."
                    ));

            BigDecimal precio = producto.getPrecio();
            if (precio == null) {
                throw new IllegalStateException("El producto no tiene un precio configurado.");
            }

            BigDecimal subtotalLinea = precio.multiply(BigDecimal.valueOf(cantidad));
            DetallePedido detalle = new DetallePedido();
            detalle.setPedido(pedido);
            detalle.setProducto(producto);
            detalle.setCantidad(cantidad);
            detalle.setPrecioUnitario(precio);
            detalle.setSubtotal(subtotalLinea);
            pedido.getDetalles().add(detalle);

            subtotalPedido = subtotalPedido.add(subtotalLinea);
        }

        pedido.setSubtotal(subtotalPedido);
        pedido.setTotal(subtotalPedido.add(COSTO_ENVIO));
        return pedidoRepository.save(pedido);
    }
}
