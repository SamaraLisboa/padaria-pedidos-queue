# 🍞 Monitor de Pedidos da Padaria com RabbitMQ

🧑‍🤝‍🧑 Integrante

Nome completo: Samara Lisboa Bueno

RA: 01241060


# 🍞 Monitor de Pedidos da Padaria com RabbitMQ

Sistema completo para monitoramento de pedidos de uma padaria em tempo real usando **Java Spring Boot** (Producer) + **RabbitMQ** + **Node.js** (Consumer) com interface web moderna.

## 📋 Arquitetura do Sistema

```
┌────────────────────┐    ┌─────────────┐    ┌─────────────────┐
│ Java Spring Boot   │───▶│  RabbitMQ   │───▶│   Node.js App   │
│   (Producer)       │    │   (Queue)   │    │   (Consumer)    │
└────────────────────┘    └─────────────┘    └─────────────────┘
        │                                          │
        ▼                                          ▼
┌─────────────────┐                    ┌─────────────────┐
│   REST API      │                    │   Web Interface │
│  (Envio JSON)   │                    │ (Visualização)  │
└─────────────────┘                    └─────────────────┘
```

---

## 🐳 1. Configurando o RabbitMQ com Docker Compose

### **Crie o arquivo `docker-compose.yml`:**

```yaml
services:
  rabbitmq:
    image: rabbitmq:3.13-management
    environment:
      RABBITMQ_DEFAULT_USER: admin
      RABBITMQ_DEFAULT_PASS: 123
    ports:
      - 5672:5672
      - 15672:15672
```

### **Execute os serviços:**

```bash
docker-compose up -d
docker-compose ps
docker-compose logs rabbitmq
docker-compose down
```

### **Verifique se estão funcionando:**

* **RabbitMQ AMQP:** localhost:5672 (admin/123)
* **RabbitMQ Management:** [http://localhost:15672](http://localhost:15672) (admin/123)

---

## ☕ 2. Aplicação Java Spring Boot (Producer)

### **Principais Classes e Fluxo**

- **Controller:**  
  O endpoint para envio de pedidos é `/pedido` (POST).  
  Exemplo:
  ```java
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
  ```

- **Service:**  
  O serviço calcula o valor total do pedido e envia para o RabbitMQ usando o template configurado.
  ```java
  @Service
  public class PedidoProducerService {
      // ...
      public void calcularValorPedido(Pedido pedido) { ... }
      public void enviarPedido(Pedido pedido) { ... }
  }
  ```

- **Configuração RabbitMQ:**  
  Utiliza `FanoutExchange` e `Queue` configurados via propriedades.
  ```java
  @Configuration
  public class RabbitMQConfig {
      @Value("${broker.exchange.name}")
      private String exchangeName;
      @Value("${broker.queue.name}")
      private String queueName;
      // Beans para Exchange, Queue, Binding e RabbitTemplate
  }
  ```

### **Dependências do `pom.xml`:**

```xml
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-web</artifactId>
</dependency>
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-amqp</artifactId>
</dependency>
<dependency>
    <groupId>com.fasterxml.jackson.core</groupId>
    <artifactId>jackson-databind</artifactId>
</dependency>
```

### **Configuração `application.properties`:**

```properties
spring.application.name=padaria-queue

broker.exchange.name=padaria.exchange
broker.queue.name=pedido.queue

spring.rabbitmq.host=localhost
spring.rabbitmq.port=5672
spring.rabbitmq.username=admin
spring.rabbitmq.password=123
```

### **Como executar a aplicação Java:**

```bash
# Na raiz do projeto Java
mvn clean install
mvn spring-boot:run

# Ou usando o JAR
java -jar target/seu-projeto.jar
```

### **Testando o endpoint Java:**

```bash
curl -X POST http://localhost:8080/pedido \
-H "Content-Type: application/json" \
-d '{
  "nomeCliente": "João Silva",
  "tipo": "retirada",
  "data": "2024-06-10",
  "itensPedido": [
    {
      "nomeProduto": "Pão Francês",
      "precoProduto": 0.5,
      "quantidadeProduto": 10
    },
    {
      "nomeProduto": "Bolo de Chocolate",
      "precoProduto": 15.0,
      "quantidadeProduto": 1
    }
  ]
}'
```
> O valor total do pedido e dos itens é calculado automaticamente pelo backend antes do envio para a fila.

---

## 🟢 3. Aplicação Node.js (Consumer)

### **Instalação:**

```bash
npm install
```

### **Estrutura do projeto Node.js:**

```
padaria-consumer/
├── package.json
├── server.js
├── public/
│   └── index.html
└── README.md
```

### **Executando:**

```bash
node server.js
```

### **Acessando:**

* **Interface Web:** [http://localhost:3000](http://localhost:3000)
* **API Status:** [http://localhost:3000/api/status](http://localhost:3000/api/status)
* **API Pedidos:** [http://localhost:3000/api/pedidos](http://localhost:3000/api/pedidos)

---

## 🔗 4. Fluxo Completo do Sistema

### **1. Envio de Pedido:**

Envie um pedido para o endpoint Java `/pedido` (ver exemplo acima).

### **2. Processamento:**

1. O Java Spring Boot recebe o POST e envia o pedido para a fila RabbitMQ.
2. O Node.js consome da fila.
3. WebSocket envia para interface em tempo real.
4. Pedido aparece na tela instantaneamente.

### **3. Resultado na Interface:**

```
✅ Pedido processado: João Silva - retirada - R$ 20,00
  • 10x Pão Francês (R$ 0,50 cada) = R$ 5,00
  • 1x Bolo de Chocolate (R$ 15,00 cada) = R$ 15,00
```

---

## 🚀 5. Testando os Endpoints Node.js

Você pode testar os endpoints usando Insomnia, Postman ou curl:

### Listar pedidos

```
GET http://localhost:3000/api/pedidos
```

### Limpar pedidos

```
POST http://localhost:3000/api/limpar-pedidos
```

### Status do sistema

```
GET http://localhost:3000/api/status
```

---

## 📝 Regras de Negócio

- Cada pedido deve conter:
  - Nome do cliente
  - Tipo do pedido (`retirada` ou `entrega`)
  - Valor total (calculado automaticamente)
  - Data do pedido
  - Lista de itens do pedido (nome, preço, quantidade, total calculado)
- O sistema exibe os 100 pedidos mais recentes.
- Pedidos podem ser limpos via endpoint ou botão na interface.
- Todos os pedidos são exibidos em tempo real para todos os navegadores conectados.

---

## 🛠️ Troubleshooting

### **RabbitMQ não conecta:**

```bash
docker-compose ps | grep rabbitmq
docker-compose logs rabbitmq
curl -u admin:123 http://localhost:15672/api/overview
```

### **Java não envia para fila:**

* Verifique credenciais no `application.properties`
* Confirme que RabbitMQ está na porta 5672
* Verifique logs da aplicação Spring

### **Node.js não recebe mensagens:**

* Confirme que a fila `pedido.queue` existe
* Verifique se as credenciais estão corretas
* Teste a conexão: [http://localhost:3000/api/status](http://localhost:3000/api/status)

### **Interface não atualiza:**

* Verifique console do browser para erros JavaScript
* Confirme que WebSocket conecta (deve mostrar "Conectado")
* Teste enviar pedido e observe logs do Node.js

---

## 🔧 Configurações Importantes

### **Portas utilizadas:**

* Java Spring Boot: 8080
* Node.js Interface: 3000
* RabbitMQ AMQP: 5672
* RabbitMQ Management: 15672

### **Credenciais padrão:**

* RabbitMQ: admin / 123

### **Nomes das filas:**

* Exchange: padaria.exchange
* Queue: pedido.queue
