package com.example.wanmuaizhushou.controller;


import com.example.wanmuaizhushou.Aiserivce.PsychologicalSupportService;
import com.example.wanmuaizhushou.Aiserivce.StructOutPut;
import com.example.wanmuaizhushou.DTO.commmand.ConsultaionSessionCreateDTO;
import com.example.wanmuaizhushou.common.Result;
import com.example.wanmuaizhushou.util.JwtTokenUtil;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/psychological-chat")
public class PsychologicalChat {

    @Autowired
    private PsychologicalSupportService psychologicalSupportService;
    @PostMapping("/session/start")
    public Result<StructOutPut.StreamChatSession> startSession(@Valid @RequestBody ConsultaionSessionCreateDTO createDTO){
        //获取当前用户
        String token = JwtTokenUtil.getCurrentToken();
        JwtTokenUtil.JwtTokenVerificationResult result = JwtTokenUtil.verifyToken(token);
        Long userId = result.getUserId();
        StructOutPut.StreamChatSession session = psychologicalSupportService.startSession(userId,createDTO);
        return Result.ok(session);
    }
}
