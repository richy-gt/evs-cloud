package cl.duoc.pedidos360.service;

import cl.duoc.pedidos360.entity.ItemPedidoEntity;
import cl.duoc.pedidos360.entity.PedidoEntity;
import cl.duoc.pedidos360.repository.PedidoRepository;
import cl.duoc.pedidos360.messaging.PedidoEventPublisher;
import cl.duoc.pedidos360.kafka.producer.PedidoKafkaProducer;
import jakarta.annotation.PostConstruct;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.*;

@Service
public class PedidoService {

    private final PedidoRepository pedidoRepository;
    private final PedidoEventPublisher pedidoEventPublisher;
    private final PedidoKafkaProducer pedidoKafkaProducer;

    public PedidoService(
            PedidoRepository pedidoRepository,
            PedidoEventPublisher pedidoEventPublisher,
            PedidoKafkaProducer pedidoKafkaProducer
    ) {
        this.pedidoRepository = pedidoRepository;
        this.pedidoEventPublisher = pedidoEventPublisher;
        this.pedidoKafkaProducer = pedidoKafkaProducer;
    }

    @PostConstruct
    public void seedInitialData() {
        if (pedidoRepository.count() == 0) {
            PedidoEntity p1 = new PedidoEntity();
            p1.setId("ped-001");
            p1.setNumeroPedido("PED-2025-001");
            p1.setClienteNombre("Distribuidora Los Andes SpA");
            p1.setClienteEmail("contacto@losandes.cl");
            p1.setClienteTelefono("+56 9 8765 4321");
            p1.setDireccionEnvio("Av. Providencia 1245, Oficina 402");
            p1.setCiudad("Santiago");
            p1.setFechaCreacion("2025-03-10T14:30:00Z");
            p1.setFechaEntregaEstimada("2025-03-15T18:00:00Z");
            p1.setEstado("EN_PREPARACION");
            p1.setPrioridad("ALTA");
            p1.setCanalVenta("PORTAL_CLIENTES");
            p1.setObservaciones("Entregar en horario de oficina. Solicitar confirmacion previa.");
            p1.setTotal(3780000.0);
            p1.addItem(new ItemPedidoEntity("it-1", "Servidor Blade Xeon 64GB", "SRV-X64-01", 2, 1450000.0, 2900000.0));
            p1.addItem(new ItemPedidoEntity("it-2", "Switch Gestionable 24 Puertos Gigabit", "NET-SW24-G", 4, 220000.0, 880000.0));
            pedidoRepository.save(p1);

            PedidoEntity p2 = new PedidoEntity();
            p2.setId("ped-002");
            p2.setNumeroPedido("PED-2025-002");
            p2.setClienteNombre("Tecnologia y Servicios Biobio Ltda.");
            p2.setClienteEmail("adquisiciones@tsbiobio.cl");
            p2.setClienteTelefono("+56 41 234 5678");
            p2.setDireccionEnvio("Calle Barros Arana 540");
            p2.setCiudad("Concepcion");
            p2.setFechaCreacion("2025-03-11T09:15:00Z");
            p2.setFechaEntregaEstimada("2025-03-14T12:00:00Z");
            p2.setEstado("DESPACHADO");
            p2.setPrioridad("MEDIA");
            p2.setCanalVenta("WEB");
            p2.setObservaciones("Despacho via Starken con numero de seguimiento.");
            p2.setTotal(1035000.0);
            p2.addItem(new ItemPedidoEntity("it-3", "Punto de Acceso Wi-Fi 6 Enterprise", "WIFI-AP6-ENT", 6, 135000.0, 810000.0));
            p2.addItem(new ItemPedidoEntity("it-4", "Cable UTP Cat6 Bobina 305m", "CAB-UTP-C6", 3, 75000.0, 225000.0));
            pedidoRepository.save(p2);

            PedidoEntity p3 = new PedidoEntity();
            p3.setId("ped-003");
            p3.setNumeroPedido("PED-2025-003");
            p3.setClienteNombre("Clinica Metropolitana Norte");
            p3.setClienteEmail("informatica@clinicamnorte.cl");
            p3.setClienteTelefono("+56 2 2987 1122");
            p3.setDireccionEnvio("Av. Independencia 1800");
            p3.setCiudad("Santiago");
            p3.setFechaCreacion("2025-03-12T16:45:00Z");
            p3.setFechaEntregaEstimada("2025-03-16T15:00:00Z");
            p3.setEstado("PENDIENTE");
            p3.setPrioridad("CRITICA");
            p3.setCanalVenta("VENTA_TELEFONICA");
            p3.setObservaciones("Instalacion requerida en sala de servidores piso 2.");
            p3.setTotal(3930000.0);
            p3.addItem(new ItemPedidoEntity("it-5", "UPS Online 3kVA Rackeable", "UPS-ON-3K", 3, 890000.0, 2670000.0));
            p3.addItem(new ItemPedidoEntity("it-6", "Modulo de Baterias Externas para UPS", "BAT-EXT-3K", 3, 420000.0, 1260000.0));
            pedidoRepository.save(p3);
        }
    }

    public List<PedidoEntity> getAllPedidos() {
        return pedidoRepository.findAllByOrderByFechaCreacionDesc();
    }

    public Optional<PedidoEntity> getPedidoById(String id) {
        return pedidoRepository.findById(id).or(() -> pedidoRepository.findByNumeroPedido(id));
    }

    @Transactional
    public PedidoEntity createPedido(PedidoEntity nuevo) {
        long seq = pedidoRepository.count() + 1;
        String nextId = "ped-" + String.format("%03d", seq);
        String nextNum = "PED-2025-" + String.format("%03d", seq);
        while (pedidoRepository.existsById(nextId) || pedidoRepository.findByNumeroPedido(nextNum).isPresent()) {
            seq++;
            nextId = "ped-" + String.format("%03d", seq);
            nextNum = "PED-2025-" + String.format("%03d", seq);
        }

        if (nuevo.getId() == null || nuevo.getId().isBlank()) {
            nuevo.setId(nextId);
        }
        if (nuevo.getNumeroPedido() == null || nuevo.getNumeroPedido().isBlank()) {
            nuevo.setNumeroPedido(nextNum);
        }
        if (nuevo.getFechaCreacion() == null || nuevo.getFechaCreacion().isBlank()) {
            nuevo.setFechaCreacion(Instant.now().toString());
        }
        applyDefaults(nuevo);
        prepareItems(nuevo);

        PedidoEntity creado = pedidoRepository.save(nuevo);
        pedidoEventPublisher.publishPedidoCreado(creado);
        pedidoKafkaProducer.publicarEventoPedido(creado, "PEDIDO_CREADO");
        pedidoKafkaProducer.publicarAuditoria(creado, "CREACION_PEDIDO", null, creado.getEstado(), "SISTEMA");
        return creado;
    }

    @Transactional
    public Optional<PedidoEntity> updatePedido(String id, PedidoEntity datos) {
        return getPedidoById(id).map(existente -> {
            String estadoAnterior = existente.getEstado();
            if (datos.getClienteNombre() != null && !datos.getClienteNombre().isBlank()) {
                existente.setClienteNombre(datos.getClienteNombre());
            }
            if (datos.getClienteEmail() != null && !datos.getClienteEmail().isBlank()) {
                existente.setClienteEmail(datos.getClienteEmail());
            }
            if (datos.getClienteTelefono() != null && !datos.getClienteTelefono().isBlank()) {
                existente.setClienteTelefono(datos.getClienteTelefono());
            }
            if (datos.getDireccionEnvio() != null && !datos.getDireccionEnvio().isBlank()) {
                existente.setDireccionEnvio(datos.getDireccionEnvio());
            }
            if (datos.getCiudad() != null && !datos.getCiudad().isBlank()) {
                existente.setCiudad(datos.getCiudad());
            }
            if (datos.getFechaEntregaEstimada() != null) {
                existente.setFechaEntregaEstimada(datos.getFechaEntregaEstimada());
            }
            if (datos.getEstado() != null && !datos.getEstado().isBlank()) {
                existente.setEstado(datos.getEstado());
            }
            if (datos.getPrioridad() != null && !datos.getPrioridad().isBlank()) {
                existente.setPrioridad(datos.getPrioridad());
            }
            if (datos.getCanalVenta() != null && !datos.getCanalVenta().isBlank()) {
                existente.setCanalVenta(datos.getCanalVenta());
            }
            if (datos.getObservaciones() != null) {
                existente.setObservaciones(datos.getObservaciones());
            }
            if (datos.getItems() != null) {
                existente.getItems().clear();
                for (ItemPedidoEntity item : datos.getItems()) {
                    existente.addItem(item);
                }
                existente.setTotal(datos.getTotal());
                prepareItems(existente);
            } else if (datos.getTotal() != null) {
                existente.setTotal(datos.getTotal());
            }

            PedidoEntity guardado = pedidoRepository.save(existente);
            pedidoKafkaProducer.publicarEventoPedido(guardado, "PEDIDO_ACTUALIZADO");
            pedidoKafkaProducer.publicarAuditoria(guardado, "ACTUALIZACION_PEDIDO", estadoAnterior, guardado.getEstado(), "SISTEMA");
            return guardado;
        });
    }

    @Transactional
    public Optional<PedidoEntity> updateEstado(String id, String nuevoEstado) {
        return getPedidoById(id).map(pedido -> {
            String estadoAnterior = pedido.getEstado();
            pedido.setEstado(nuevoEstado);
            PedidoEntity guardado = pedidoRepository.save(pedido);
            pedidoKafkaProducer.publicarEventoPedido(guardado, "ESTADO_ACTUALIZADO");
            pedidoKafkaProducer.publicarAuditoria(guardado, "CAMBIO_ESTADO", estadoAnterior, nuevoEstado, "SISTEMA");
            return guardado;
        });
    }

    @Transactional
    public boolean deletePedido(String id) {
        return getPedidoById(id).map(pedido -> {
            pedidoRepository.delete(pedido);
            pedidoKafkaProducer.publicarEventoPedido(pedido, "PEDIDO_ELIMINADO");
            pedidoKafkaProducer.publicarAuditoria(pedido, "ELIMINACION_PEDIDO", pedido.getEstado(), "ELIMINADO", "SISTEMA");
            return true;
        }).orElse(false);
    }

    private void applyDefaults(PedidoEntity pedido) {
        if (pedido.getEstado() == null || pedido.getEstado().isBlank()) {
            pedido.setEstado("PENDIENTE");
        }
        if (pedido.getCiudad() == null || pedido.getCiudad().isBlank()) {
            pedido.setCiudad("Santiago");
        }
        if (pedido.getClienteTelefono() == null || pedido.getClienteTelefono().isBlank()) {
            pedido.setClienteTelefono("+56 9 0000 0000");
        }
        if (pedido.getDireccionEnvio() == null || pedido.getDireccionEnvio().isBlank()) {
            pedido.setDireccionEnvio("Sin direccion especificada");
        }
        if (pedido.getPrioridad() == null || pedido.getPrioridad().isBlank()) {
            pedido.setPrioridad("MEDIA");
        }
        if (pedido.getCanalVenta() == null || pedido.getCanalVenta().isBlank()) {
            pedido.setCanalVenta("WEB");
        }
    }

    private void prepareItems(PedidoEntity pedido) {
        if (pedido.getItems() != null) {
            int itemIdx = 1;
            double totalCalculado = 0.0;
            for (ItemPedidoEntity item : pedido.getItems()) {
                if (item.getId() == null || item.getId().isBlank()) {
                    item.setId(pedido.getId() + "-it-" + itemIdx++);
                }
                item.setPedido(pedido);
                if (item.getSubtotal() == null) {
                    double precio = item.getPrecioUnitario() != null ? item.getPrecioUnitario() : 0.0;
                    int cant = item.getCantidad() != null ? item.getCantidad() : 1;
                    item.setSubtotal(precio * cant);
                }
                totalCalculado += item.getSubtotal();
            }
            if (pedido.getTotal() == null) {
                pedido.setTotal(totalCalculado);
            }
        } else if (pedido.getTotal() == null) {
            pedido.setTotal(0.0);
        }
    }

    public Map<String, Object> getEstadisticas() {
        List<PedidoEntity> todos = pedidoRepository.findAll();
        double totalMonto = todos.stream().mapToDouble(PedidoEntity::getTotal).sum();

        Map<String, Object> stats = new HashMap<>();
        stats.put("totalPedidos", todos.size());
        stats.put("totalMonto", totalMonto);
        stats.put("pedidosPendientes", pedidoRepository.countByEstado("PENDIENTE"));
        stats.put("pedidosEnPreparacion", pedidoRepository.countByEstado("EN_PREPARACION"));
        stats.put("pedidosDespachados", pedidoRepository.countByEstado("DESPACHADO"));
        stats.put("pedidosEntregados", pedidoRepository.countByEstado("ENTREGADO"));
        stats.put("pedidosCancelados", pedidoRepository.countByEstado("CANCELADO"));

        return stats;
    }
}
