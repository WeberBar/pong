package com.portifolio.pong.module.game.infra;

import java.util.ArrayList;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import org.springframework.stereotype.Component;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.TextWebSocketHandler;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.portifolio.pong.module.room.application.RoomManager;
import com.portifolio.pong.module.room.application.dto.GameMessageDto;
import com.portifolio.pong.module.room.application.dto.RoomDto;
import com.portifolio.pong.module.room.domain.Room;
import com.portifolio.pong.module.room.domain.DuplicateNameException;
import com.portifolio.pong.module.room.domain.ThereIsNoSpaceException;

@Component
public class WebSocketHandler extends TextWebSocketHandler {

    public static final Map<String, WebSocketSession> activeSessions = new ConcurrentHashMap<>();

    private final RoomManager roomManager;
    private final ObjectMapper objectMapper;

    public WebSocketHandler(RoomManager roomManager, ObjectMapper objectMapper) {
        this.roomManager = roomManager;
        this.objectMapper = objectMapper;
    }

    @Override
    protected void handleTextMessage(WebSocketSession session, TextMessage message) throws Exception {
        try {
            String payload = message.getPayload();
            GameMessageDto dto = objectMapper.readValue(payload, GameMessageDto.class);

            switch (dto.type()) {
                case "CRIAR_SALA" -> {
                    String code = roomManager.createRoom(session.getId(), dto.player().getNome());
                    session.sendMessage(new TextMessage("{\"tipo\": \"SALA_CRIADA\", \"codigo\": \"" + code + "\"}"));
                }

                case "ENTRAR_SALA" -> {
                    roomManager.joinRoom(dto.codeRoom(), session.getId(), dto.player().getNome());
                    session.sendMessage(new TextMessage("{\"tipo\": \"JOGADOR_ENTROU\", \"mensagem\": \"Conectado com sucesso!\"}"));
                }

                case "MOVER_RAQUETE" -> {
                    roomManager.movePlayer(session.getId(), dto.direction());
                }

                case "BUSCAR_SALAS" -> {
                    ArrayList<RoomDto> listRoom = new ArrayList<>();
                    for (Room room : roomManager.getActiveRooms().values()) {
                        RoomDto roomDto = new RoomDto(room.getCodeGameRoom(), room.getPlayers().size());
                        listRoom.add(roomDto);
                    }

                    Map<String, Object> resposta = Map.of(
                        "tipo", "LISTA_SALAS",
                        "salas", listRoom
                    );

                    String jsonString = objectMapper.writeValueAsString(resposta);
                    session.sendMessage(new TextMessage(jsonString));
                }
            }

        } catch (DuplicateNameException | ThereIsNoSpaceException e) {
            session.sendMessage(new TextMessage("{\"tipo\": \"ERRO\", \"mensagem\": \"" + e.getMessage() + "\"}"));
        } catch (Exception e) {
            System.err.println("Erro inesperado no WebSocket: " + e.getMessage());
        }
    }

    @Override
    public void afterConnectionEstablished(WebSocketSession session) {
        activeSessions.put(session.getId(), session);
    }

    @Override
    public void afterConnectionClosed(WebSocketSession session, org.springframework.web.socket.CloseStatus status) {
        String sessionId = session.getId();
        String roomCode = roomManager.getPlayerRooms().get(sessionId);

        if (roomCode != null) {
            var room = roomManager.getActiveRooms().get(roomCode);
            if (room != null) {
                for (String opponentSessionId : room.getPlayers().keySet()) {
                    if (!opponentSessionId.equals(sessionId)) {
                        WebSocketSession opponentSession = activeSessions.get(opponentSessionId);
                        if (opponentSession != null && opponentSession.isOpen()) {
                            try {
                                opponentSession.sendMessage(new TextMessage("{\"type\": \"OPONENTE_DESCONECTOU\"}"));
                            } catch (Exception e) {}
                        }
                    }
                }
            }
        }

        activeSessions.remove(sessionId);
        roomManager.removePlayer(sessionId);
    }
}
