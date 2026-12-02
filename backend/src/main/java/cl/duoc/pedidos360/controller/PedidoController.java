package cl.duoc.pedidos360.controller;

import cl.duoc.pedidos360.entity.PedidoEntity;
import cl.duoc.pedidos360.service.PedidoService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/pedidos")
public class PedidoController {

    private final PedidoService pedidoService;

    public PedidoController(PedidoService pedidoService) {
        this.pedidoService = pedidoService;
    }

    @GetMapping
    public ResponseEntity<List<PedidoEntity>> listarPedidos() {
        return ResponseEntity.ok(pedidoService.getAllPedidos());
    }

    @GetMapping("/{id}")
    public ResponseEntity<PedidoEntity> obtenerPedido(@PathVariable String id) {
        return pedidoService.getPedidoById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<PedidoEntity> crearPedido(@RequestBody PedidoEntity nuevoPedido) {
        if (nuevoPedido.getClienteNombre() == null || nuevoPedido.getClienteNombre().isBlank()
                || nuevoPedido.getClienteEmail() == null || nuevoPedido.getClienteEmail().isBlank()) {
            return ResponseEntity.badRequest().build();
        }
        PedidoEntity creado = pedidoService.createPedido(nuevoPedido);
        return ResponseEntity.status(HttpStatus.CREATED).body(creado);
    }

    @PutMapping("/{id}")
    public ResponseEntity<PedidoEntity> actualizarPedido(
            @PathVariable String id,
            @RequestBody PedidoEntity pedidoActualizado
    ) {
        return pedidoService.updatePedido(id, pedidoActualizado)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PatchMapping("/{id}/estado")
    public ResponseEntity<PedidoEntity> actualizarEstado(
            @PathVariable String id,
            @RequestBody Map<String, String> body
    ) {
        String nuevoEstado = body.get("estado");
        if (nuevoEstado == null || nuevoEstado.isBlank()) {
            return ResponseEntity.badRequest().build();
        }

        return pedidoService.updateEstado(id, nuevoEstado)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminarPedido(@PathVariable String id) {
        if (pedidoService.deletePedido(id)) {
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.notFound().build();
    }

    @GetMapping("/estadisticas")
    public ResponseEntity<Map<String, Object>> obtenerEstadisticas() {
        return ResponseEntity.ok(pedidoService.getEstadisticas());
    }
}
