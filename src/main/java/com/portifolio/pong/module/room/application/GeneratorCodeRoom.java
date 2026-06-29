package com.portifolio.pong.module.room.application;

import java.util.Random;

public class GeneratorCodeRoom {

    private static final String CARACTERESALPHA = "ABCDEFGHIJKLMNOPQRSTUVWXYZ";
    private static final String CARACTERESNUMERIC = "0123456789";
    private static final Random RANDOM = new Random();

    public static String gerarCode() {
        StringBuilder sb = new StringBuilder(8);
        for (int i = 0; i < 4; i++) {
            sb.append(CARACTERESALPHA.charAt(RANDOM.nextInt(CARACTERESALPHA.length())));
        }
        for (int i = 0; i < 4; i++) {
            sb.append(CARACTERESNUMERIC.charAt(RANDOM.nextInt(CARACTERESNUMERIC.length())));
        }
        
        return sb.toString();
    }
}
