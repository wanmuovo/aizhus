package com.example.wanmuaizhushou.server;

import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.StrUtil;
import com.example.wanmuaizhushou.DTO.commmand.ConsultaionSessionCreateDTO;
import com.example.wanmuaizhushou.entily.ConsultationSession;
import com.example.wanmuaizhushou.entily.User;
import com.example.wanmuaizhushou.mapper.ConsultationSessionMapper;
import com.example.wanmuaizhushou.mapper.UserMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
public class ConsultationSessionService {
    @Autowired
    private ConsultationSessionMapper consultationSessionMapper;
    @Autowired
      private UserMapper userMapper;
      public ConsultationSession createSession(Long userId, ConsultaionSessionCreateDTO createDTO ){
           User user = userMapper.selectById(userId);
           if(user != null){
                ConsultationSession session = ConsultationSession.builder()
                        .userId(userId)
                        .sessionTitle(createDTO.getSessionTitle())
                        .startedAt(LocalDateTime.now())
                        .build();
                if (StrUtil.isBlank(createDTO.getSessionTitle())){
                    session.setSessionTitle(String.format("万慕AI助手 -" + DateUtil.format(LocalDateTime.now(), "MM-dd HH:mm")));
                }
                //插入会话
                consultationSessionMapper.insert(session);
                return session;
           }
          return null;
      }
}
