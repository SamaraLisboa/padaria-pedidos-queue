package padaria.padariaqueue.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Service;
import padaria.padariaqueue.config.RabbitMQConfig;
import padaria.padariaqueue.model.Itens;
import padaria.padariaqueue.model.Pedido;

@Service
public class PedidoProducerService {

    private final RabbitTemplate rabbitTemplate;
    private final RabbitMQConfig rabbitMQConfig;
    private final ObjectMapper objectMapper;

    public PedidoProducerService(RabbitTemplate rabbitTemplate, ObjectMapper objectMapper, RabbitMQConfig rabbitMQConfig) {
        this.rabbitTemplate = rabbitTemplate;
        this.objectMapper = objectMapper;
        this.rabbitMQConfig = rabbitMQConfig;
    }

    public void calcularValorPedido(Pedido pedido) {
        double valorTotal = 0.0;
        if (pedido.getItensPedido() != null) {
            for (Itens item : pedido.getItensPedido()) {
                double precoTotalItem = item.getPrecoProduto() * item.getQuantidadeProduto();
                item.setPrecoTotal(precoTotalItem);
                valorTotal += precoTotalItem;
            }
        }
        pedido.setValor(valorTotal);
    }

    public void enviarPedido(Pedido pedido) {
        calcularValorPedido(pedido);
        try {
            String json = objectMapper.writeValueAsString(pedido);
            rabbitTemplate.convertAndSend(rabbitMQConfig.getExchangeName(), "", json);
            System.out.println("Pedido enviado -> " + json);
        } catch (JsonProcessingException e) {
            throw new RuntimeException("Erro ao converter transação em JSON", e);
        }
    }
}
