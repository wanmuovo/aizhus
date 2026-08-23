package com.example.wanmuaizhushou.Aiserivce;

import com.example.wanmuaizhushou.DTO.commmand.ConsultaionSessionCreateDTO;
import com.example.wanmuaizhushou.entily.ConsultationSession;
import com.example.wanmuaizhushou.server.ConsultationMessageService;
import com.example.wanmuaizhushou.server.ConsultationSessionService;

import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service
@Slf4j
public class PsychologicalSupportService {
    @Resource
    private ConsultationMessageService consultationMessageService;

    @Resource
    private ConsultationSessionService consultationSessionService;

    public StructOutPut.StreamChatSession startSession(Long userId, ConsultaionSessionCreateDTO createDTO ){
            ConsultationSession session = consultationSessionService.createSession(userId, createDTO);

            consultationMessageService.saveMessage(session.getId(), createDTO.getInitialMessage(),null);

          String sessionId = "session_"+session.getId();
                  return new StructOutPut.StreamChatSession(
                          sessionId,
                          userId,
                          createDTO.getInitialMessage(),
                          System.currentTimeMillis(),
                          System.currentTimeMillis() +86400000,//24小时
                          1,
                          "ACTIVE"
                  );


    }
}
