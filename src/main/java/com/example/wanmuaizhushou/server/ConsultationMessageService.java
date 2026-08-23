package com.example.wanmuaizhushou.server;

import com.example.wanmuaizhushou.entily.ConsultationMessage;
import com.example.wanmuaizhushou.entily.ConsultationSession;
import com.example.wanmuaizhushou.mapper.ConsultationMessageMapper;
import com.example.wanmuaizhushou.mapper.ConsultationSessionMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
public class ConsultationMessageService {
    @Autowired
    private ConsultationMessageMapper consultationMessageMapper;
    @Autowired
    private ConsultationSessionMapper consultationSessionMapper;

    public ConsultationMessage saveMessage(Long sessionId , String content,String emotionTag){
        //构建用户消息体
        ConsultationMessage userMessage = ConsultationMessage.builder()
                .sessionId(sessionId)
                .senderType(1)
                .messageType(1)
                .content(content)
                .emotionTag(emotionTag)
                .createdAt(LocalDateTime.now())

                .build();
        consultationMessageMapper.insert(userMessage);
        return userMessage;
    }
}
