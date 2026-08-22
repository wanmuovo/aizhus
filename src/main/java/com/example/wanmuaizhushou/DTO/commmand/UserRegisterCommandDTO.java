package com.example.wanmuaizhushou.DTO.commmand;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class UserRegisterCommandDTO {
     @NotBlank(message = "用户名不能为空")
     @Size(min = 3, max = 10, message = "用户名长度必须在3到10位之间")
     @Pattern(regexp = "^[a-zA-Z0-9_]+$", message = "用户名只能包含字母、数字和下划线")
     private String username;
     @NotBlank(message = "邮箱不能为空")
     @Size(min = 4, max = 50, message = "邮箱长度必须在4到50位之间")
     private String email;
     @NotBlank(message = "昵称不能为空")
     @Size(min = 2, max = 50, message = "昵称长度必须在2到50位之间")
     private String nickname;
     @Pattern(regexp = "^1[3-9]\\d{9}$", message = "手机号格式错误")
     private String phone;
     @NotBlank(message = "密码不能为空")
     @Size(min = 6, max = 20, message = "密码长度必须在6到20位之间")
     private String password;
     @NotBlank(message = "确认密码不能为空")
     private String confirmPassword;
     private Integer gender;
     private Integer userType =1;
}
