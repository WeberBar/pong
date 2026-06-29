package com.portifolio.pong.module.room.domain;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import com.portifolio.pong.module.ball.domain.Ball;
import com.portifolio.pong.module.player.domain.Player;
import lombok.Data;

@Data
public class Room {
    
    private String codeGameRoom;
    private Map<String, Player> players;
    private Ball ball;

    public Room(String codeGameRoom){
        this.codeGameRoom = codeGameRoom;
        this.players = new ConcurrentHashMap<>(2);
        this.ball = new Ball();
    }

    public boolean addPlayer(String sessionId, Player player){
        if(players.size() < 2){
            player.setSessionId(sessionId);
            players.put(sessionId, player);
            return true;
        } else {
            return false;
        }
    }
}