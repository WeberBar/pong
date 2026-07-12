package com.portifolio.pong.module.room.application;

import java.util.ArrayList;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.stereotype.Service;

import com.portifolio.pong.module.player.domain.Player;
import com.portifolio.pong.module.room.domain.DuplicateNameException;
import com.portifolio.pong.module.room.domain.Room;
import com.portifolio.pong.module.room.domain.ThereIsNoSpaceException;


import lombok.Getter;

@Service
@Getter
public class RoomManager {

    private final Map<String, Room> activeRooms = new ConcurrentHashMap<>();
    private final Map<String, String> playerRooms = new ConcurrentHashMap<>();

    public String createRoom(String sessionId, String playerName) {
        String code = GeneratorCodeRoom.gerarCode();
        while (activeRooms.containsKey(code)) {
            code = GeneratorCodeRoom.gerarCode();
        }

        Room newRoom = new Room(code);
        Player hostPlayer = new Player(playerName, 24);
        
        newRoom.addPlayer(sessionId, hostPlayer);
        activeRooms.put(code, newRoom);
        playerRooms.put(sessionId, code);
        
        return code;
    }

    public boolean joinRoom(String roomCode, String sessionId, String playerName) {
        if (activeRooms.containsKey(roomCode)) {
            Room room = activeRooms.get(roomCode);

            boolean nameInUse = room.getPlayers().values().stream()
                .anyMatch(p -> p.getNome().equalsIgnoreCase(playerName));
            if (nameInUse) {
                throw new DuplicateNameException("Este nome já está em uso nesta sala");
            }

            Player guestPlayer = new Player(playerName, 764);

            if (!room.addPlayer(sessionId, guestPlayer)) {
                throw new ThereIsNoSpaceException("A Sala já está lotada");
            }

            playerRooms.put(sessionId, roomCode);
            return true;
        }
        return false;
    }

    public void movePlayer(String sessionId, String direction) {
        String roomCode = playerRooms.get(sessionId);
        if (roomCode == null) return; 

        Room room = activeRooms.get(roomCode);
        if (room == null) return;

        Player player = room.getPlayers().get(sessionId);
        if (player != null) {
            player.setDirection(direction);
        }
    }

    public void removePlayer(String sessionId) {
        String roomCode = playerRooms.remove(sessionId); 
        if (roomCode != null) {
            Room room = activeRooms.get(roomCode);
            if (room != null) {
                room.getPlayers().remove(sessionId); 
                if (room.getPlayers().isEmpty()) {
                    activeRooms.remove(roomCode);
                }
            }
        }
    }
    // Destrói a sala e limpa os atalhos quando o jogo acaba oficialmente
    public void endMatch(String roomCode) {
        Room room = activeRooms.remove(roomCode);
        if (room != null) {
            for (String sessionId : room.getPlayers().keySet()) {
                playerRooms.remove(sessionId);
            }
        }

    }

  
}