package com.example.wanmuaizhushou.util;

import com.auth0.jwt.JWT;
import com.auth0.jwt.algorithms.Algorithm;
import com.example.wanmuaizhushou.config.JwtConfig;
import org.springframework.context.ApplicationContext;
import org.springframework.context.ApplicationContextAware;
import org.springframework.stereotype.Component;

import java.util.Date;

@Component
public class JwtTokenUtil implements ApplicationContextAware {
    private static final String ISSUER = "mental_health_assistant";
    //用于在静态方法中获取Bean
    private static ApplicationContext applicationContext;

    @Override
    public void setApplicationContext(ApplicationContext applicationContext) {


        JwtTokenUtil.applicationContext = applicationContext;
    }

    private static JwtConfig getJwtConfig() {
        return applicationContext.getBean(JwtConfig.class);
    }

    //生成JWT
    public static String generateToken(String username, String userId, Integer roleType) {
        try {
            //获取JWT配置
            JwtConfig jwtConfig = getJwtConfig();
            //生成签名的算法
            Algorithm algorithm = Algorithm.HMAC256(jwtConfig.getSecret());
            //生成过期时间戳
            Date expiration = new Date(System.currentTimeMillis() + jwtConfig.getExpiration());

            String token = JWT.create()
                    .withSubject(username)
                    .withClaim("userId", userId)
                    .withClaim("roleType", roleType)
                    .withExpiresAt(expiration) //过期时间
                    .withIssuedAt(new Date())  //签发时间
                    .withIssuer(ISSUER)        //签发者
                    .sign(algorithm);         //签名
            return token;
        } catch (Exception e) {
            throw new RuntimeException("JWT生成失败", e);
        }
    }
}