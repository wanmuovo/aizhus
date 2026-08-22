package com.example.wanmuaizhushou.controller;

import com.example.wanmuaizhushou.DTO.commmand.UserLoginCommandDTO;
import com.example.wanmuaizhushou.DTO.commmand.UserRegisterCommandDTO;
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


    /**
     * 用户登录
     * @param userLoginCommandDTO
     * @return
     */
    @PostMapping("/login")
    public Result<UserLoginResponseDTO> login(@Valid @RequestBody UserLoginCommandDTO  userLoginCommandDTO) {
        System.out.println(userLoginCommandDTO.getUsername());
        System.out.println(userLoginCommandDTO.getPassword());
        Result<UserLoginResponseDTO> result = userService.login(userLoginCommandDTO);
        System.out.println(result);
        return result;
    }

    @PostMapping("/add")
    public Result<UserLoginResponseDTO.UserDetailResponseDTO> add(@Valid @RequestBody UserRegisterCommandDTO userRegisterCommandDTO) {
        return userService.add(userRegisterCommandDTO);
    }

}
