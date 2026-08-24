package com.example.wanmuaizhushou.controller;


import cn.hutool.json.JSONUtil;
import com.example.wanmuaizhushou.Aiserivce.PsychologicalSupportService;
import com.example.wanmuaizhushou.Aiserivce.StructOutPut;
import com.example.wanmuaizhushou.DTO.commmand.ConsultaionSessionCreateDTO;
import com.example.wanmuaizhushou.DTO.commmand.ConsultationStreamDTO;
import com.example.wanmuaizhushou.common.Result;
import com.example.wanmuaizhushou.common.ResultCode;
import com.example.wanmuaizhushou.util.JwtTokenUtil;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.codec.ServerSentEvent;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.reactive.result.view.Fragment;
import reactor.core.publisher.Flux;

import java.time.Duration;
import java.util.Map;

@RestController
@RequestMapping("/api/psychological-chat")
public class PsychologicalChat {

    @Autowired
    private PsychologicalSupportService psychologicalSupportService;
    @PostMapping("/session/start")
    public Result<StructOutPut.StreamChatSession> startSession(@Valid @RequestBody ConsultaionSessionCreateDTO createDTO){
        //获取当前用户ID
        Long userId = JwtTokenUtil.getCurrentUserId();
        StructOutPut.StreamChatSession session = psychologicalSupportService.startSession(userId,createDTO);
        return Result.ok(session);
    }

    @PostMapping( value = "/stream",produces = "text/event-stream")
    public Flux<ServerSentEvent<String> > streamChat(@Valid @RequestBody ConsultationStreamDTO streamDTO){
        //获取当前用户ID
        Long userId = JwtTokenUtil.getCurrentUserId();
        //异常处理
        if(userId == null){
            return  Flux.just(ServerSentEvent.<String>builder()
                            .event("error")
                            .data(JSONUtil.toJsonStr(Result.error(ResultCode.UNAUTHORIZED.getCode(), ResultCode.UNAUTHORIZED.getMsg(), "用户未登录")))
                   .build());
        }
        return psychologicalSupportService.streamPsychologicalSupport(streamDTO.getSessionId(),streamDTO.getUserMessage())
                .map(Fragment -> {
                    return ServerSentEvent.<String>builder()
                            .event("message")
                            .data(JSONUtil.toJsonStr(Result.ok(Map.of("content",Fragment,"type","text"))))
                            .build();
                })
                .concatWith(Flux.just(ServerSentEvent.<String>builder()
                        .event("done")
                        .data("{}")
                        .build())).delayElements(Duration.ofMillis(50));//添加50ms延迟，避免数据流过快导致浏览器卡顿

    }
}
