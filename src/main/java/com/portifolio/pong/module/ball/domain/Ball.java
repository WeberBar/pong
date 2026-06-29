package com.portifolio.pong.module.ball.domain;

import com.portifolio.pong.module.player.domain.Player;
import lombok.Data;

@Data
public class Ball {
    
    private double x = 400;
    private double y = 300;
    private double velocityX = 5; 
    private double velocityY = 5; 
    private final double radius = 10;

    public void move() {
        this.x += this.velocityX;
        this.y += this.velocityY;
    }

    public void checkWallCollision(double screenHeight) {
        // Bate no teto ou no chão
        if (this.y - radius <= 0 || this.y + radius >= screenHeight) {
            this.velocityY *= -1; 
        }
    }

    public void checkPaddleCollision(Player p1, Player p2) {
        // Colisão com P1 (Esquerda)
        if (this.x - radius <= p1.getX() + p1.getWidth() &&
            this.x + radius >= p1.getX() &&
            this.y + radius >= p1.getY() &&
            this.y - radius <= p1.getY() + p1.getHeight()) {
            
            this.velocityX = Math.abs(this.velocityX); // Força ir para a direita
        }
        
        // Colisão com P2 (Direita)
        if (this.x + radius >= p2.getX() &&
            this.x - radius <= p2.getX() + p2.getWidth() &&
            this.y + radius >= p2.getY() &&
            this.y - radius <= p2.getY() + p2.getHeight()) {
            
            this.velocityX = -Math.abs(this.velocityX); // Força ir para a esquerda
        }
    }

    public void reset() {
        this.x = 400;
        this.y = 300;
        // Joga a bola para um lado aleatório quando reseta
        this.velocityX = 5 * (Math.random() > 0.5 ? 1 : -1);
        this.velocityY = 5 * (Math.random() > 0.5 ? 1 : -1);
    }
}