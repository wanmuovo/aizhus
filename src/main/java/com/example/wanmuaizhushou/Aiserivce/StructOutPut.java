package com.example.wanmuaizhushou.Aiserivce;

import lombok.Data;


public class StructOutPut {
    public record StreamChatSession(
        String sessionId,
        Long userHash,
        String initialMessage,

        Long startTime,

        Long expiryTime,
        Integer messageCount,
        String status
    ){}
}

