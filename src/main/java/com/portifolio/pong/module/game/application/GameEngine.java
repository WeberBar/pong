package com.portifolio.pong.module.game.application;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;

import com.portifolio.pong.module.game.infra.WebSocketHandler;
import com.portifolio.pong.module.player.domain.Player;
import com.portifolio.pong.module.room.domain.Room;
import com.portifolio.pong.module.room.application.RoomManager;

@Service
public class GameEngine {

    private final RoomManager roomManager;

    public GameEngine(RoomManager roomManager) {
        this.roomManager = roomManager;
    }

    @Scheduled(fixedRate = 16)
    public void gameLoop() {
        for (Room room : roomManager.getActiveRooms().values()) {
            
            if (room.getPlayers().size() == 2) {
                Player p1 = null;
                Player p2 = null;

                // Move as raquetes e identifica quem é quem
                for (Player p : room.getPlayers().values()) {
                    p.move(600);
                    if (p.getX() == 24) p1 = p;
                    else p2 = p;
                }

                if (p1 != null && p2 != null) {
                    // Física da Bola
                    room.getBall().move();
                    room.getBall().checkWallCollision(600);
                    room.getBall().checkPaddleCollision(p1, p2);

                    // Sistema de Pontuação (Passou das raquetes)
                    if (room.getBall().getX() < 0) {
                        p2.setScore(p2.getScore() + 1);
                        room.getBall().reset();
                    } else if (room.getBall().getX() > 800) {
                        p1.setScore(p1.getScore() + 1);
                        room.getBall().reset();
                    }
                    // NOVO: Verifica Fim de Jogo (7 pontos)
                    if (p1.getScore() >= 7 || p2.getScore() >= 7) {
                        String winner = p1.getScore() >= 7 ? p1.getNome() : p2.getNome();
                        String gameOverMsg = String.format("{\"type\": \"FIM_DE_JOGO\", \"vencedor\": \"%s\"}", winner);
                        
                        for (String sessionId : room.getPlayers().keySet()) {
                            WebSocketSession session = WebSocketHandler.activeSessions.get(sessionId);
                            if (session != null && session.isOpen()) {
                                try { session.sendMessage(new TextMessage(gameOverMsg)); } catch (Exception e) {}
                            }
                        }
                        // Encerra a partida no servidor
                        roomManager.endMatch(room.getCodeGameRoom());
                        continue; // Pula para a próxima sala do loop
                    }
                }
                
                // Envia estado para os jogadores
                String gameStateJson = gerarJsonEstado(room, p1, p2);
                for (String sessionId : room.getPlayers().keySet()) {
                    WebSocketSession session = WebSocketHandler.activeSessions.get(sessionId);
                    if (session != null && session.isOpen()) {
                        try {
                            session.sendMessage(new TextMessage(gameStateJson));
                        } catch (Exception e) {
                            System.err.println("Erro ao enviar estado");
                        }
                    }
                }
            }
        }
    }

    private String gerarJsonEstado(Room room, Player p1, Player p2) {
        if (p1 == null || p2 == null) return "{}";
        return String.format(
            "{\"type\": \"ATUALIZAR_JOGO\", \"ballX\": %s, \"ballY\": %s, \"p1Y\": %s, \"p2Y\": %s, \"p1Score\": %s, \"p2Score\": %s}",
            room.getBall().getX(),
            room.getBall().getY(),
            p1.getY(),
            p2.getY(),
            p1.getScore(),
            p2.getScore()
        );
    }
}