package com.example.wanmuaizhushou.server;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.example.wanmuaizhushou.DTO.commmand.UserLoginCommandDTO;
import com.example.wanmuaizhushou.DTO.response.UserLoginResponseDTO;
import com.example.wanmuaizhushou.common.Result;
import com.example.wanmuaizhushou.entily.User;
import com.example.wanmuaizhushou.enumclass.UserStatus;
import com.example.wanmuaizhushou.exeception.BusinessException;
import com.example.wanmuaizhushou.mapper.UserMapper;
import com.example.wanmuaizhushou.server.convert.UserConvert;
import com.example.wanmuaizhushou.util.JwtTokenUtil;
import jakarta.annotation.Resource;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class UserService {
    @Resource
    private UserMapper userMapper;

    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    public UserLoginResponseDTO  login (UserLoginCommandDTO  commandDTO){
        //构建查询条件
        LambdaQueryWrapper<User> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(User::getUsername, commandDTO.getUsername())
                .or()
                .eq(User::getEmail, commandDTO.getUsername());

        //查询用户
        User user = userMapper.selectOne(queryWrapper);
        System.out.println(user);
        if(user == null){
            throw new BusinessException("用户不存在");
        }
        //验证密码
        String  inputPassword = commandDTO.getPassword().trim();
        if(!passwordEncoder.matches(inputPassword, user.getPassword())){
            throw new BusinessException("密码错误");
        }

        //检查用户状态
        if(!user.isActive()){
            throw new BusinessException("用户已被禁用,请联系管理员");


        }

        //生成JWT令牌
        String token = JwtTokenUtil.generateToken(user.getId(), user.getUsername(), user.getUserType());
        System.out.println(token);
        UserLoginResponseDTO.UserDetailResponseDTO userInfo = UserConvert.entityToDetailResponse(user);
        return UserConvert.entityToLoginResponse(token, userInfo);
    }

}
