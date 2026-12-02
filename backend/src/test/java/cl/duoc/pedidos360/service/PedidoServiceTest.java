package cl.duoc.pedidos360.service;

import cl.duoc.pedidos360.entity.ItemPedidoEntity;
import cl.duoc.pedidos360.entity.PedidoEntity;
import cl.duoc.pedidos360.kafka.producer.PedidoKafkaProducer;
import cl.duoc.pedidos360.messaging.PedidoEventPublisher;
import cl.duoc.pedidos360.repository.PedidoRepository;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class PedidoServiceTest {

    @Test
    void createUpdateAndDeletePedidoCrudFlow() {
        PedidoRepository repository = mock(PedidoRepository.class);
        PedidoEventPublisher rabbitPublisher = mock(PedidoEventPublisher.class);
        PedidoKafkaProducer kafkaProducer = mock(PedidoKafkaProducer.class);
        PedidoService service = new PedidoService(repository, rabbitPublisher, kafkaProducer);

        when(repository.count()).thenReturn(3L);
        when(repository.existsById("ped-004")).thenReturn(false);
        when(repository.findByNumeroPedido("PED-2025-004")).thenReturn(Optional.empty());
        when(repository.save(any(PedidoEntity.class))).thenAnswer(inv -> inv.getArgument(0));

        PedidoEntity nuevo = new PedidoEntity();
        nuevo.setClienteNombre("Cliente Cloud");
        nuevo.setClienteEmail("cloud@duoc.cl");
        nuevo.setItems(List.of(new ItemPedidoEntity(null, "Servidor", "SRV-1", 2, 500.0, null)));

        PedidoEntity creado = service.createPedido(nuevo);
        assertEquals("ped-004", creado.getId());
        assertEquals(1000.0, creado.getTotal());
        verify(rabbitPublisher).publishPedidoCreado(creado);
        verify(kafkaProducer).publicarEventoPedido(creado, "PEDIDO_CREADO");

        when(repository.findById("ped-004")).thenReturn(Optional.of(creado));
        PedidoEntity cambios = new PedidoEntity();
        cambios.setCiudad("Valparaiso");
        cambios.setEstado("DESPACHADO");
        Optional<PedidoEntity> actualizado = service.updatePedido("ped-004", cambios);
        assertTrue(actualizado.isPresent());
        assertEquals("Valparaiso", actualizado.get().getCiudad());
        assertEquals("DESPACHADO", actualizado.get().getEstado());

        assertTrue(service.deletePedido("ped-004"));
        verify(repository).delete(creado);
        verify(kafkaProducer).publicarEventoPedido(creado, "PEDIDO_ELIMINADO");
    }
}
