package com.example.wanmuaizhushou.DTO.commmand;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class UserLoginCommandDTO {
    @NotBlank(message = "用户名或邮箱不能为空")
    @Size (max =20, message = "用户名或邮箱长度不能超过20个字符")
    private String username;
    @NotBlank(message = "密码不能为空")
    @Size (max =20,min =6, message = "密码长度必须在6到20个字符之间")
    private String password;
}
