package com.portifolio.pong.module.room.application.dto;

import com.portifolio.pong.module.player.domain.Player;

public record GameMessageDto(String type, String codeRoom, Player player, String direction) {
}
