package com.example.wanmuaizhushou.util;

import com.example.wanmuaizhushou.DTO.response.UserLoginResponseDTO;
import com.example.wanmuaizhushou.common.ResultCode;
import com.example.wanmuaizhushou.config.SecurityConfig;
import com.example.wanmuaizhushou.enumclass.UserStatus;
import com.example.wanmuaizhushou.server.UserService;
import jakarta.annotation.Resource;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Collections;
import java.util.List;

@Slf4j
@Component
public class JwtAuthicationFilter extends OncePerRequestFilter {
    @Resource
    private UserService userService;
    @Override
    protected boolean shouldNotFilter(HttpServletRequest request){
        String requestUri = request.getRequestURI();
        return SecurityConfig.isPublicPATH(requestUri);
    }
    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain chain) throws
            ServletException, IOException {
        //1.提取JWT token
        String token = JwtTokenUtil.extractToken(request);
        if(StringUtils.hasText(token)){
          //验证token获取用户信息
          JwtTokenUtil.JwtTokenVerificationResult validationResult = JwtTokenUtil.verifyToken(token);
          if(validationResult != null && validationResult.isValid()){
              //3.查询用户信息并验证用户状态
              UserLoginResponseDTO.UserDetailResponseDTO userInfo = userService.getUserById(validationResult.getUserId());
              log.info("用户信息:{}", userInfo);
              if(userInfo != null && UserStatus.NORMAL.getCode().equals(userInfo.getStatus())){
                  //4.创建Spring Security认证对象
                    List<SimpleGrantedAuthority> authorities = Collections.singletonList(new
                            SimpleGrantedAuthority("ROLE_"+validationResult.getRoleType()));
                    //创建UsernamePasswordAuthenticationToken对象
                    UsernamePasswordAuthenticationToken authentication = new UsernamePasswordAuthenticationToken(
                            validationResult.getUsername(),
                            null,
                            authorities);
                    //设置Spring Security上下文
                    SecurityContextHolder.getContext().setAuthentication(authentication);

                    //将token储存到请求头中
                    request.setAttribute("jwtToken", token);
              }else{
                  clearSecurityContext();
                  ResponseUtil.writeError(response, ResultCode.TOKEN_ACCESS_FORBIDDEN);
                  return;
              }

          }else{
              clearSecurityContext();
              ResponseUtil.writeError(response, ResultCode.TOKEN_INVALID);
              return;
          }
        }else {
            //没有token
            clearSecurityContext();
            ResponseUtil.writeError(response, ResultCode.ACCESS_UNAUTHORIZED);
            return;
        }
        //继续过滤器链
        chain.doFilter(request, response);
    }
    //清除Spring Security上下文
    private void clearSecurityContext() {
        SecurityContextHolder.clearContext();
    }
}
