package com.portifolio.pong.module.player.domain;

import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class Player {

    private String nome;
    private String sessionId;
    
    private int x; 
    private int y = 255; 
    private int score = 0;
    
    private int velocityY = 0; 
    private final int width = 12;
    private final int height = 90;
    private final int speed = 10; 

    public Player(String nome, int x) {
        this.nome = nome;
        this.x = x;
    }

    public void setDirection(String direction) {
        if ("CIMA".equals(direction)) {
            this.velocityY = -speed;
        } else if ("BAIXO".equals(direction)) {
            this.velocityY = speed;
        } else if ("STOP".equals(direction)) {
            this.velocityY = 0;
        }
    }

    public void move(int screenHeight) {
        this.y += this.velocityY;
        if (this.y < 0) this.y = 0;
        if (this.y + height > screenHeight) this.y = screenHeight - height;
    }
}