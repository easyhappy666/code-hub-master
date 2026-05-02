package com.codehub.common;

import com.codehub.model.entity.SysUser;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.MethodParameter;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.bind.support.WebDataBinderFactory;
import org.springframework.web.context.request.NativeWebRequest;
import org.springframework.web.method.support.HandlerMethodArgumentResolver;
import org.springframework.web.method.support.ModelAndViewContainer;

import java.util.Map;

/**
 * 自定义参数解析器，用于解析 @CurrentUser 注解
 *
 * @author Code Hub Team
 */
@Slf4j
@Component
public class UserArgumentResolver implements HandlerMethodArgumentResolver {

    @Override
    public boolean supportsParameter(MethodParameter parameter) {
        // 支持 @CurrentUser 注解的参数
        return parameter.hasParameterAnnotation(CurrentUser.class);
    }

    @Override
    public Object resolveArgument(MethodParameter parameter, 
                                   ModelAndViewContainer mavContainer,
                                   NativeWebRequest webRequest, 
                                   WebDataBinderFactory binderFactory) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        
        if (authentication != null && authentication.getPrincipal() instanceof Map) {
            Map<String, Object> userInfo = (Map<String, Object>) authentication.getPrincipal();
            
            // 如果参数类型是 Map，直接返回
            if (parameter.getParameterType().equals(Map.class)) {
                return userInfo;
            }
            
            // 如果参数类型是 SysUser，创建并填充对象
            if (SysUser.class.isAssignableFrom(parameter.getParameterType())) {
                SysUser sysUser = new SysUser();
                if (userInfo.get("id") != null) {
                    sysUser.setId(((Number) userInfo.get("id")).longValue());
                }
                if (userInfo.get("username") != null) {
                    sysUser.setUsername((String) userInfo.get("username"));
                }
                return sysUser;
            }
        }
        
        return null;
    }
}
