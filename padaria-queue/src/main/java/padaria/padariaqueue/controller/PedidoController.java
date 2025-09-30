package padaria.padariaqueue.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import padaria.padariaqueue.model.Pedido;
import padaria.padariaqueue.service.PedidoProducerService;

@RestController
@RequestMapping("/pedido")
public class PedidoController {

    private final PedidoProducerService producerService;

    public PedidoController(PedidoProducerService producerService) {
        this.producerService = producerService;
    }

    @PostMapping
    public ResponseEntity<Pedido> enviarTransacao(@RequestBody Pedido pedido) {
        producerService.enviarPedido(pedido);
        return new ResponseEntity<>(pedido, HttpStatus.CREATED);
    }

}
