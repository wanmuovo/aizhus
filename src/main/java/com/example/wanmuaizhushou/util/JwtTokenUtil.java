package com.example.wanmuaizhushou.util;

import com.auth0.jwt.JWT;
import com.auth0.jwt.algorithms.Algorithm;
import com.auth0.jwt.exceptions.JWTCreationException;
import com.auth0.jwt.exceptions.JWTVerificationException;
import com.auth0.jwt.interfaces.DecodedJWT;
import com.auth0.jwt.interfaces.JWTVerifier;
import com.example.wanmuaizhushou.config.JwtConfig;
import jakarta.servlet.ServletRegistration;
import jakarta.servlet.http.HttpServletRequest;
import lombok.Getter;
import org.springframework.context.ApplicationContext;
import org.springframework.context.ApplicationContextAware;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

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
    //提取token
    public static String extractToken(HttpServletRequest request) {
        if(request ==null){
            return null;
        }
        //优先从token头获取，其次从Authorization头获取
        String tokenHeader = request.getHeader("token");
        if(!StringUtils.hasText(tokenHeader)){
            tokenHeader = request.getHeader("Authorization");
        }
        if(StringUtils.hasText(tokenHeader)){
            //去掉可能误带的前后空格和双引号
            String token = tokenHeader.trim();
            if(token.startsWith("\"") && token.endsWith("\"")){
                token = token.substring(1, token.length() - 1);
            }
            //去掉Bearer前缀
            if(token.startsWith("Bearer ")){
                token = token.substring(7);
            }
            return token;
        }
        return null;
    }

    //获取当前token
    public static String getCurrentToken() {
     ServletRequestAttributes  attributes=(ServletRequestAttributes)  RequestContextHolder.getRequestAttributes();
     if(attributes != null){
         HttpServletRequest request = attributes.getRequest();
         String token =(String) request.getAttribute("jwtToken");
         if(token != null){
             return token;
         }
        String headerToken = extractToken(request);
         return headerToken;
     }
     return null;
    }

    //获取当前登录用户的ID
    public static Long getCurrentUserId() {
        String token = getCurrentToken();
        if (!StringUtils.hasText(token)) {
            return null;
        }
        JwtTokenVerificationResult result = verifyToken(token);
        return result != null ? result.getUserId() : null;
    }

    //验证token
    public static JwtTokenVerificationResult verifyToken(String token) {
        DecodedJWT jwt;
        try {
            jwt = verifyAndDecode(token);
        } catch (JWTVerificationException e) {
            //token无效或已过期，返回null
            return null;
        }
        String userIdStr = jwt.getClaim("userId").asString();
        Long userId = StringUtils.hasText(userIdStr) ? Long.parseLong(userIdStr) : null;
        String username = jwt.getSubject();

        //角色的类型
        Integer roleType =  null;
        try {
            roleType = jwt.getClaim("roleType").asInt();
        } catch (Exception e) {
            String roleTypeStr = jwt.getClaim("roleType").asString();
            if(StringUtils.hasText(roleTypeStr)){
                roleType = Integer.parseInt(roleTypeStr);
            }
        }
        if(userId != null  && StringUtils.hasText(username) && roleType != null) {
            return new JwtTokenVerificationResult(userId, roleType, username, true);
        }

        return null;
    }
    public static DecodedJWT verifyAndDecode(String token) {
        if (!StringUtils.hasText(token)) {
            throw new JWTVerificationException("token不能为空");
        }
        //token解码
        Algorithm algorithm = Algorithm.HMAC256(getJwtConfig().getSecret());
        JWTVerifier verifier = JWT.require(algorithm)
                .withIssuer(ISSUER)
                .build();
        return verifier.verify(token);
    }

    //token验证结果封装类
    @Getter
    public static class JwtTokenVerificationResult {
        private final Long userId;
        private final Integer roleType;
        private final String username;
        private final boolean valid;

        public JwtTokenVerificationResult(Long userId, Integer roleType, String username, boolean valid) {
            this.userId = userId;
            this.roleType = roleType;
            this.username = username;
            this.valid = valid;
        }
    }

}
