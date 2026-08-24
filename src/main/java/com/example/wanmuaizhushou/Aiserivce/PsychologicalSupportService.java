package com.example.wanmuaizhushou.Aiserivce;

import com.example.wanmuaizhushou.DTO.commmand.ConsultaionSessionCreateDTO;
import com.example.wanmuaizhushou.DTO.response.ConsultationMessageResponseDTO;
import com.example.wanmuaizhushou.entily.ConsultationSession;
import com.example.wanmuaizhushou.server.ConsultationMessageService;
import com.example.wanmuaizhushou.server.ConsultationSessionService;

import com.networknt.schema.SchemaLocation;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.chat.messages.Message;
import org.springframework.ai.chat.messages.SystemMessage;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.result.view.Fragment;
import reactor.core.publisher.Flux;

import java.util.ArrayList;
import java.util.List;

@Service
@Slf4j
public class PsychologicalSupportService {
    @Autowired
    @Qualifier("open-ai")
    private ChatClient chatClient;

    @Autowired
    private ChatMemory chatMemory;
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
    public Flux<String> streamPsychologicalSupport(String sessionId ,String message){
        //创建响应流
        return Flux.create(sink -> {
            //sink.next("数据1) //发送消息
            //sink.complete();//完成
            //sink.error(new RuntimeException("错误"));//错误
            Long dbsessionId = extractSessionId(sessionId);
            if(dbsessionId == null){
                sink.error(new RuntimeException("sessionId格式错误"));
                return;
            }
            //判断是否是初始消息
            boolean isInitialMessage = false;
            //判断是否是初始消息,避免重复保存
            Integer messageCount = consultationMessageService.getMessageCountBySessionId(dbsessionId);
           if(messageCount == 1){
               ConsultationMessageResponseDTO lastMessage = consultationMessageService.getLastMessageBySessionId(dbsessionId);
                if(lastMessage != null && lastMessage.getSenderType() == 1 && lastMessage.getContent().equals(message)){
                    isInitialMessage = true;
                }
           }
           if(isInitialMessage){
               //保存用户消息到数据库
               consultationMessageService.saveMessage(dbsessionId, message, null);
           }
            //进行流式对话
            //生成对话记忆管理
            String conversationId = "conversation_"+sessionId;
            //构建系统提示词
            List<Message> userMessages = new ArrayList<>();
            userMessages.add(new UserMessage(message));
            chatMemory.add(conversationId, userMessages);
             Prompt prompt = new Prompt(List.of(
                    new SystemMessage(PromptManage.PSYCHOLOGICAL_SUPPORT_SYSTEM_PROMPT)
            ));

             //用于存储AI完成的响应
             StringBuilder fullResponse = new StringBuilder();
             //使用prompt进行流式对话
            chatClient.prompt(prompt)
                    .user(message)
                    .advisors(advisorSpec -> advisorSpec.param(ChatMemory.CONVERSATION_ID, conversationId))
                    .stream()
                    .content()
                    .doOnNext(Fragment ->{
                        fullResponse.append(Fragment);
                        sink.next(Fragment);
                    })
                    .doOnComplete(() ->{
                        String completeResponse = fullResponse.toString();
                        consultationMessageService.saveAiMessage(dbsessionId, completeResponse, "openai");
                        //添加AI回复到chatMemory
                        List<Message> aiMessages = new ArrayList<>();
                        aiMessages.add(new UserMessage(completeResponse));
                        chatMemory.add(conversationId, aiMessages);
                        sink.complete();
                                           })
                    .doOnError(error ->{
                        sink.error(error);
                    })
                    .subscribe(); //订阅流

        });

    }

    //获取参数中的sessionId
    public Long extractSessionId(String sessionId){
        if(sessionId != null && sessionId.startsWith("session_")){
           String IdStr = sessionId.substring("session_".length());
           return Long.parseLong(IdStr);
        }
        return null;
    }
}
