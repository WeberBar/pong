package com.portifolio.pong.module.room.domain;

public class ThereIsNoSpaceException extends RuntimeException {

    public ThereIsNoSpaceException(String message) {
        super(message);
    }
}
