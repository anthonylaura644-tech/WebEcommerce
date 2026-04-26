package com.allprocess.sac.config;

import com.allprocess.sac.model.*;
import com.allprocess.sac.repository.*;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Configuration
public class DataSeeder {

    @Bean
    public CommandLineRunner seed(ClienteRepository clienteRepo,
                                  ProductoRepository productoRepo,
                                  PedidoRepository pedidoRepo,
                                  UsuarioRepository usuarioRepo) {
        return args -> {
            Cliente adrian, maria, carlos;

            if (clienteRepo.count() == 0) {
                adrian = clienteRepo.save(new Cliente("Adrian Cliente", "adrian@correo.com", "987654321",
                        "Av. Industrial 123, Lima", "20512345678"));
                maria = clienteRepo.save(new Cliente("Maria Lopez", "maria@correo.com", "912345678",
                        "Jr. Las Flores 456, Arequipa", "20587654321"));
                carlos = clienteRepo.save(new Cliente("Carlos Ramirez", "carlos@correo.com", "955667788",
                        "Calle Comercio 789, Trujillo", "20511223344"));
            } else {
                List<Cliente> all = clienteRepo.findAll();
                adrian = all.get(0);
                maria = all.size() > 1 ? all.get(1) : adrian;
                carlos = all.size() > 2 ? all.get(2) : adrian;
            }

            if (usuarioRepo.count() == 0) {
                Usuario admin = new Usuario("admin", "admin123", "Administrador General",
                        "admin@allprocess.com", "999000111", RolUsuario.ADMIN, null);
                Usuario trab = new Usuario("trabajador", "trab123", "Juan Trabajador",
                        "trabajador@allprocess.com", "988000222", RolUsuario.TRABAJADOR, null);
                Usuario cli = new Usuario("adrian", "cli123", "Adrian Cliente",
                        "adrian@correo.com", "987654321", RolUsuario.CLIENTE, adrian.getId());
                usuarioRepo.saveAll(List.of(admin, trab, cli));
            }

            if (productoRepo.count() == 0) {
                productoRepo.saveAll(List.of(
                        new Producto("PRD-001", "Panel HMI 7\"",
                                "Pantalla tactil HMI de 7 pulgadas para automatizacion industrial.",
                                "Automatizacion", new BigDecimal("1299.50"), 12, "/img/producto-hmi.png"),
                        new Producto("PRD-002", "PLC S7-300",
                                "Controlador logico programable Siemens S7-300, modular.",
                                "Automatizacion", new BigDecimal("847.75"), 8, "/img/producto-plc.png"),
                        new Producto("PRD-003", "Variador de Frecuencia 5HP",
                                "Variador de frecuencia para motor trifasico 5HP.",
                                "Energia", new BigDecimal("1450.00"), 5, "/img/producto-variador.png"),
                        new Producto("PRD-004", "Sensor Inductivo M18",
                                "Sensor inductivo M18, distancia 8mm, NPN NA.",
                                "Sensores", new BigDecimal("78.90"), 60, "/img/producto-sensor.png"),
                        new Producto("PRD-005", "Contactor 3P 25A",
                                "Contactor tripolar 25A bobina 220V AC.",
                                "Energia", new BigDecimal("145.00"), 30, "/img/producto-contactor.png"),
                        new Producto("PRD-006", "Rele Termico 9-13A",
                                "Rele termico de proteccion 9-13A.",
                                "Energia", new BigDecimal("98.50"), 22, "/img/producto-rele.png")
                ));
            }

            if (pedidoRepo.count() == 0) {
                Producto hmi = productoRepo.findByCodigo("PRD-001").orElseThrow();
                Producto plc = productoRepo.findByCodigo("PRD-002").orElseThrow();
                Producto sensor = productoRepo.findByCodigo("PRD-004").orElseThrow();
                Producto contactor = productoRepo.findByCodigo("PRD-005").orElseThrow();

                Pedido p1 = new Pedido("ORD-2026-001", LocalDate.of(2026, 4, 13), adrian,
                        EstadoPedido.PENDIENTE, BigDecimal.ZERO);
                p1.getDetalles().add(new DetallePedido(p1, hmi, 1, hmi.getPrecio()));
                p1.getDetalles().add(new DetallePedido(p1, plc, 1, plc.getPrecio()));
                p1.recalcularTotal();

                Pedido p2 = new Pedido("ORD-2026-002", LocalDate.of(2026, 4, 13), adrian,
                        EstadoPedido.EN_CAMINO, BigDecimal.ZERO);
                p2.getDetalles().add(new DetallePedido(p2, hmi, 1, hmi.getPrecio()));
                p2.getDetalles().add(new DetallePedido(p2, plc, 1, plc.getPrecio()));
                p2.recalcularTotal();

                Pedido p3 = new Pedido("ORD-2026-003", LocalDate.of(2026, 4, 13), adrian,
                        EstadoPedido.ENTREGADO, BigDecimal.ZERO);
                p3.getDetalles().add(new DetallePedido(p3, hmi, 1, hmi.getPrecio()));
                p3.getDetalles().add(new DetallePedido(p3, plc, 1, plc.getPrecio()));
                p3.recalcularTotal();

                Pedido p4 = new Pedido("ORD-2026-004", LocalDate.of(2026, 4, 14), maria,
                        EstadoPedido.PENDIENTE, BigDecimal.ZERO);
                p4.getDetalles().add(new DetallePedido(p4, sensor, 10, sensor.getPrecio()));
                p4.getDetalles().add(new DetallePedido(p4, contactor, 4, contactor.getPrecio()));
                p4.recalcularTotal();

                Pedido p5 = new Pedido("ORD-2026-005", LocalDate.of(2026, 4, 15), carlos,
                        EstadoPedido.EN_CAMINO, BigDecimal.ZERO);
                p5.getDetalles().add(new DetallePedido(p5, plc, 2, plc.getPrecio()));
                p5.recalcularTotal();

                pedidoRepo.saveAll(List.of(p1, p2, p3, p4, p5));
            }
        };
    }
}
