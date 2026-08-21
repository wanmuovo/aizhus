package com.example.wanmuaizhushou.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;
import org.springframework.stereotype.Component;

@Data
@Component
@ConfigurationProperties(prefix = "jwt")
public class JwtConfig {
//    secret: MySecretKeyForJWT2025!@$%&*()_+SecretKeyHash      #JWT密钥
//    expiration: 86400000    #JWT令牌过期时间
//    header: Authorization   #JWT令牌头名称
//    refresh-expiration: 604800000  #刷新令牌过期时间
//    token-prefix: "Bearer "  #JWT令牌前缀
//
    private String secret ;
    private long expiration;
    private long refreshExpiration;
    private String tokenPrefix;
    private String header;
}
