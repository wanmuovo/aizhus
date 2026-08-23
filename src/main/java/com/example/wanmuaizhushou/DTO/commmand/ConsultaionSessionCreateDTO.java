package com.example.wanmuaizhushou.DTO.commmand;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class ConsultaionSessionCreateDTO {
    @Size(min = 1, max = 200, message = "会话标题长度必须在1到200之间字符")
    private String sessionTitle;
    @NotBlank(message = "初始消息不能为空")
    @Size(min = 1, max = 2000, message = "初始消息长度必须在1到20000之间字符")
    private String initialMessage;
}
