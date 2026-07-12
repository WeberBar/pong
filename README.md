# Pong Multiplayer

Jogo de Pong multiplayer em tempo real com frontend integrado, construído com **Spring Boot** e **WebSocket**.

## Tecnologias

- Java 21
- Spring Boot 4.1
- WebSocket (Spring WebSocket nativo)
- Lombok
- Jackson

## Como rodar

**Pré-requisitos:** Java 21 e Maven instalados.

```bash
./mvnw spring-boot:run
```

Acesse o jogo em `http://localhost:8080`. O endpoint WebSocket fica em `ws://localhost:8080/game-connect`.

## Como jogar

1. Abra `http://localhost:8080` no browser
2. Digite seu nome
3. **Criar Sala** — gera um código para compartilhar com o adversário
4. **Listar Salas** — veja as salas abertas e entre em uma
5. **Entrar por código** — cole o código recebido e clique em Entrar
6. Controles: `W / S` ou `↑ / ↓` para mover a raquete

## Protocolo de mensagens

A comunicação é feita via JSON.

### Cliente → Servidor

| `type`          | Campos adicionais                         | Descrição                        |
|-----------------|-------------------------------------------|----------------------------------|
| `CRIAR_SALA`    | `player: { nome }`                        | Cria uma nova sala               |
| `ENTRAR_SALA`   | `codeRoom`, `player: { nome }`            | Entra em uma sala existente      |
| `BUSCAR_SALAS`  | —                                         | Lista as salas disponíveis       |
| `MOVER_RAQUETE` | `direction: "CIMA" \| "BAIXO" \| "STOP"` | Move a raquete do jogador        |

### Servidor → Cliente

| `type`                 | Descrição                                      |
|------------------------|------------------------------------------------|
| `SALA_CRIADA`          | Confirmação com o código da sala criada        |
| `JOGADOR_ENTROU`       | Confirmação de entrada na sala                 |
| `LISTA_SALAS`          | Array `salas` com código e número de jogadores |
| `ATUALIZAR_JOGO`       | Estado do jogo a cada ~16ms (60 FPS)           |
| `FIM_DE_JOGO`          | Fim da partida com o nome do `vencedor`        |
| `OPONENTE_DESCONECTOU` | Notificação quando o adversário sai            |
| `ERRO`                 | Mensagem de erro (ex: sala lotada)             |

**Exemplo de payload `ATUALIZAR_JOGO`:**
```json
{
  "type": "ATUALIZAR_JOGO",
  "ballX": 412.5,
  "ballY": 288.0,
  "p1Y": 240,
  "p2Y": 300,
  "p1Score": 2,
  "p2Score": 1
}
```

## Regras do jogo

- Campo: **800 × 600** pixels
- Raquetes: 12 × 90px — P1 na esquerda (x=24), P2 na direita (x=764)
- Bola começa no centro (400, 300) com velocidade aleatória ao resetar
- Ponto marcado quando a bola ultrapassa a raquete adversária
- **Primeiro a 7 pontos vence**
- A sala é destruída automaticamente ao fim da partida

## Estrutura do projeto

```
src/main/java/com/portifolio/pong/
├── config/
│   ├── AppConfig.java           # Bean do ObjectMapper
│   └── WebSocketConfig.java     # Registra o endpoint /game-connect
├── module/
│   ├── ball/domain/Ball.java    # Física da bola
│   ├── player/domain/Player.java# Movimento e estado da raquete
│   ├── game/
│   │   ├── application/GameEngine.java  # Game loop a 60 FPS (@Scheduled 16ms)
│   │   └── infra/WebSocketHandler.java  # Roteamento de mensagens WebSocket
│   └── room/
│       ├── domain/
│       │   ├── Room.java
│       │   └── ThereIsNoSpaceException.java
│       └── application/
│           ├── dto/
│           │   ├── GameMessageDto.java  # DTO de entrada WebSocket
│           │   └── RoomDto.java         # DTO de listagem de salas
│           ├── RoomManager.java         # Gerencia salas e jogadores
│           └── GeneratorCodeRoom.java   # Gera código único de sala
└── PongApplication.java

src/main/resources/static/index.html    # Frontend do jogo
```

## Testando com wscat

```bash
npm install -g wscat
wscat -c ws://localhost:8080/game-connect

# Criar sala
{"type":"CRIAR_SALA","player":{"nome":"Jogador1"}}

# Buscar salas abertas
{"type":"BUSCAR_SALAS"}

# Mover raquete
{"type":"MOVER_RAQUETE","direction":"CIMA"}
{"type":"MOVER_RAQUETE","direction":"STOP"}
```
