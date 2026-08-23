package com.example.wanmuaizhushou.server;

import cn.hutool.json.JSON;
import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.example.wanmuaizhushou.DTO.commmand.UserLoginCommandDTO;
import com.example.wanmuaizhushou.DTO.commmand.UserRegisterCommandDTO;
import com.example.wanmuaizhushou.DTO.response.UserLoginResponseDTO;
import com.example.wanmuaizhushou.common.Result;
import com.example.wanmuaizhushou.entily.User;
import com.example.wanmuaizhushou.enumclass.UserStatus;
import com.example.wanmuaizhushou.enumclass.UserType;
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

    /**
     * 用户登录
     * @param commandDTO
     * @return
     */
    public Result<UserLoginResponseDTO>  login (UserLoginCommandDTO  commandDTO){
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
        String token = JwtTokenUtil.generateToken(user.getUsername(), String.valueOf(user.getId()), user.getUserType());
        System.out.println(token);
        UserLoginResponseDTO.UserDetailResponseDTO userInfo = UserConvert.entityToDetailResponse(user);
        return Result.ok(UserConvert.entityToLoginResponse(token, userInfo));
    }

    /**
     * 用户注册
     * @param userRegisterCommandDTO
     * @return
     */
    public Result<UserLoginResponseDTO.UserDetailResponseDTO> add(UserRegisterCommandDTO userRegisterCommandDTO){
        System.out.println(JSONUtil.parseObj(userRegisterCommandDTO));
        //检查用户名是否存在
        LambdaQueryWrapper<User> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(User::getUsername, userRegisterCommandDTO.getUsername());
        User user = userMapper.selectOne(queryWrapper);
        if(user != null){
            throw new BusinessException("用户名已存在");
        }
        //检查邮箱是否存在
        queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(User::getEmail, userRegisterCommandDTO.getEmail());
        user = userMapper.selectOne(queryWrapper);
        if(user != null){
            throw new BusinessException("邮箱已存在");
        }
        //判断用户类型
        if(!UserType.isValidCode(userRegisterCommandDTO.getUserType())){
            throw new BusinessException("用户类型无效");
        }

        //创建用户实体
        String password = passwordEncoder.encode(userRegisterCommandDTO.getPassword().trim());
        User newUser = UserConvert.registerCommandToEntity(userRegisterCommandDTO, password);
        newUser.setStatus(UserStatus.NORMAL.getCode());
        if (newUser.getUserType() == null) {
            newUser.setUserType(UserType.USER.getCode());
        }
        userMapper.insert(newUser);
        UserLoginResponseDTO.UserDetailResponseDTO userInfo = UserConvert.entityToDetailResponse(newUser);
        return Result.ok(userInfo);
    }

    public UserLoginResponseDTO.UserDetailResponseDTO getUserById(Long userId){
        User user = userMapper.selectById(userId);
        if(user == null){
            throw new BusinessException("用户不存在");
        }
        if (!user.isActive()){
            throw new BusinessException("用户已被禁用,请联系管理员");
        }

        return UserConvert.entityToDetailResponse(user);
    }

}
