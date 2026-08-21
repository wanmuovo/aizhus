package com.example.wanmuaizhushou.controller;

import com.example.wanmuaizhushou.DTO.commmand.UserLoginCommandDTO;
import com.example.wanmuaizhushou.DTO.response.UserLoginResponseDTO;
import com.example.wanmuaizhushou.common.Result;
import com.example.wanmuaizhushou.server.UserService;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/user")
@Slf4j
public class User {

    @Resource
    private UserService userService;

    @PostMapping("/login")
    public Result<UserLoginResponseDTO> login(@Valid @RequestBody UserLoginCommandDTO  commandDTO) {
        UserLoginResponseDTO result = userService.login(commandDTO);
        System.out.println(result);
        return Result.ok(result);
    }
}
