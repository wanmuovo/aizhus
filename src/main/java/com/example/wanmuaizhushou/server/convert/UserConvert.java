package com.example.wanmuaizhushou.server.convert;

import com.example.wanmuaizhushou.DTO.commmand.UserRegisterCommandDTO;
import com.example.wanmuaizhushou.DTO.response.UserLoginResponseDTO;
import com.example.wanmuaizhushou.entily.User;

import java.time.format.DateTimeFormatter;

public class UserConvert {

    private static final DateTimeFormatter DATE_TIME_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    public static UserLoginResponseDTO.UserDetailResponseDTO entityToDetailResponse(User user) {
        UserLoginResponseDTO.UserDetailResponseDTO userInfo = new UserLoginResponseDTO.UserDetailResponseDTO();
        userInfo.setId(user.getId());
        userInfo.setUsername(user.getUsername());
        userInfo.setEmail(user.getEmail());
        userInfo.setNickname(user.getNickname());
        userInfo.setPhone(user.getPhone());
        userInfo.setGender(user.getGender());
        userInfo.setGenderDisplayName(toGenderDisplayName(user.getGender()));
        userInfo.setUserType(user.getUserType());
        userInfo.setUserTypeDisplayName(toUserTypeDisplayName(user.getUserType()));
        userInfo.setStatus(user.getStatus());
        userInfo.setStatusDisplayName(toStatusDisplayName(user.getStatus()));
        userInfo.setDisplayName(user.getNickname() != null && !user.getNickname().trim().isEmpty()
                ? user.getNickname() : user.getUsername());
        userInfo.setCreatedAt(user.getCreatedAt() != null ? user.getCreatedAt().format(DATE_TIME_FORMATTER) : null);
        userInfo.setUpdatedAt(user.getUpdatedAt() != null ? user.getUpdatedAt().format(DATE_TIME_FORMATTER) : null);
        return userInfo;
    }


    public static User registerCommandToEntity(UserRegisterCommandDTO commandDTO, String password) {
        User user = new User();
        user.setUsername(commandDTO.getUsername());
        user.setEmail(commandDTO.getEmail());
        user.setNickname(commandDTO.getNickname());
        user.setPhone(commandDTO.getPhone());
        user.setGender(commandDTO.getGender());
        user.setUserType(commandDTO.getUserType());
        user.setPassword(password);
        return user;
    }




    public static UserLoginResponseDTO entityToLoginResponse(String token, UserLoginResponseDTO.UserDetailResponseDTO userInfo) {
        UserLoginResponseDTO response = new UserLoginResponseDTO();
        response.setToken(token);
        response.setRoleType(userInfo.getUserType() != null ? String.valueOf(userInfo.getUserType()) : null);
        response.setUserInfo(userInfo);
        return response;
    }

    private static String toGenderDisplayName(Integer gender) {
        if (gender == null) {
            return "未知";
        }
        return switch (gender) {
            case 1 -> "男";
            case 2 -> "女";
            default -> "未知";
        };
    }

    private static String toUserTypeDisplayName(Integer userType) {
        if (userType == null) {
            return "未知";
        }
        return switch (userType) {
            case 1 -> "普通用户";
            case 2 -> "管理员";
            default -> "未知";
        };
    }

    private static String toStatusDisplayName(Integer status) {
        if (status == null) {
            return "未知";
        }
        return switch (status) {
            case 0 -> "禁用";
            case 1 -> "正常";
            default -> "未知";
        };
    }
}
