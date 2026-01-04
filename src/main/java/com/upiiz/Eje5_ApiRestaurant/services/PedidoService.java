package com.upiiz.Eje5_ApiRestaurant.services;

import com.upiiz.Eje5_ApiRestaurant.entities.Pedido;
import com.upiiz.Eje5_ApiRestaurant.entities.Platillo;
import com.upiiz.Eje5_ApiRestaurant.entities.DetallePedido;
import com.upiiz.Eje5_ApiRestaurant.repositories.PedidoRepository;
import com.upiiz.Eje5_ApiRestaurant.repositories.PlatilloRepository;
import com.upiiz.Eje5_ApiRestaurant.repositories.DetallePedidoRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Service
public class PedidoService {

    private final PedidoRepository pedidoRepository;
    private final PlatilloRepository platilloRepository;
    private final DetallePedidoRepository detallePedidoRepository;

    public PedidoService(PedidoRepository pedidoRepository,
                         PlatilloRepository platilloRepository,
                         DetallePedidoRepository detallePedidoRepository) {
        this.pedidoRepository = pedidoRepository;
        this.platilloRepository = platilloRepository;
        this.detallePedidoRepository = detallePedidoRepository;
    }

    public Pedido savePedido(Pedido pedido) {
        pedido.setFecha(LocalDate.now());
        pedido.setTotal(0.0);
        return pedidoRepository.save(pedido);
    }

    public List<Pedido> getAllPedidos() {
        return pedidoRepository.findAll();
    }

    public Optional<Pedido> getPedidoById(Long id) {
        return pedidoRepository.findById(id);
    }

    public Pedido updatePedido(Long id, Pedido pedido) {
        pedido.setId(id);
        return pedidoRepository.save(pedido);
    }

    public void deletePedido(Long id) {
        pedidoRepository.deleteById(id);
    }

    public Pedido agregarPlatillo(Long idPedido, Long idPlatillo) {
        Pedido pedido = pedidoRepository.findById(idPedido)
                .orElseThrow(() -> new RuntimeException("Pedido no encontrado"));
        Platillo platillo = platilloRepository.findById(idPlatillo)
                .orElseThrow(() -> new RuntimeException("Platillo no encontrado"));

        DetallePedido detalle = new DetallePedido();
        detalle.setPedido(pedido);
        detalle.setPlatillo(platillo);
        detalle.setPrecioActual(platillo.getPrecio());
        detallePedidoRepository.save(detalle);

        pedido.setTotal(pedido.getTotal() + platillo.getPrecio());
        pedidoRepository.save(pedido);
        return pedido;
    }

    public Pedido quitarPlatillo(Long idPedido, Long idPlatillo) {
        Pedido pedido = pedidoRepository.findById(idPedido)
                .orElseThrow(() -> new RuntimeException("Pedido no encontrado"));
        List<DetallePedido> detalles = detallePedidoRepository.findByPedidoId(idPedido);

        detalles.stream()
                .filter(d -> d.getPlatillo().getId().equals(idPlatillo))
                .findFirst()
                .ifPresent(d -> {
                    pedido.setTotal(pedido.getTotal() - d.getPrecioActual());
                    detallePedidoRepository.delete(d);
                });

        pedidoRepository.save(pedido);
        return pedido;
    }

    public List<DetallePedido> listarPlatillosPedido(Long idPedido) {
        return detallePedidoRepository.findByPedidoId(idPedido);
    }
}

