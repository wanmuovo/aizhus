package com.example.wanmuaizhushou.config;

import cn.hutool.core.text.AntPathMatcher;
import cn.hutool.json.JSONUtil;
import com.example.wanmuaizhushou.common.Result;
import com.example.wanmuaizhushou.common.ResultCode;
import com.example.wanmuaizhushou.util.JwtAuthicationFilter;
import jakarta.servlet.DispatcherType;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class SecurityConfig {
    private static final AntPathMatcher antPathMatcher =new AntPathMatcher();
    private static final String[] PUBLIC_URLS = {
            "/",
            "/api/test",
            "/api/user/login",
            "/api/user/add"
    };
    public static Boolean isPublicPATH(String requestUri){
        for (String publicPath :PUBLIC_URLS){
            if (antPathMatcher.match(publicPath,requestUri)){
                return true;
            }
        }
        return false;
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http, JwtAuthicationFilter jwtAuthicationFilter) throws Exception {
        http.csrf(AbstractHttpConfigurer::disable)
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                //配置请求的接收规则
                .authorizeHttpRequests(authorize -> authorize
                        //允许所有请求
                        .requestMatchers(PUBLIC_URLS).permitAll()
                        //放行异步分发(SSE等响应式接口),原请求已认证
                        .dispatcherTypeMatchers(DispatcherType.ASYNC).permitAll()
                        //其他请求需要认证
                        .anyRequest().authenticated()
                )
                //未认证时返回401而不是默认的403
                .exceptionHandling(ex -> ex.authenticationEntryPoint((request, response, authException) -> {
                    response.setStatus(401);
                    response.setContentType("application/json;charset=UTF-8");
                    response.getWriter().write(JSONUtil.toJsonStr(
                            Result.error(ResultCode.UNAUTHORIZED.getCode(), ResultCode.UNAUTHORIZED.getMsg(), null)));
                }))
                //添加JWT认证过滤器
                .addFilterBefore(jwtAuthicationFilter, UsernamePasswordAuthenticationFilter.class);

              return http.build();
    }

}
