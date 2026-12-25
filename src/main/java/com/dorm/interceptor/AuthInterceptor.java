package com.dorm.interceptor;

import com.dorm.common.Result;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.http.HttpMethod;
import org.springframework.web.servlet.HandlerInterceptor;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

/**
 * 简易登录拦截：前端登录成功后把 dormId 放进请求头，缺失就返回 403。
 */
public class AuthInterceptor implements HandlerInterceptor {

    private final ObjectMapper mapper = new ObjectMapper();

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        // 跨域预检请求放行
        if (HttpMethod.OPTIONS.matches(request.getMethod())) {
            return true;
        }
        String dormId = request.getHeader("dormId");
        if (dormId != null && !dormId.trim().isEmpty()) {
            return true;
        }
        response.setStatus(200);
        response.setContentType("application/json;charset=utf-8");
        response.getWriter().write(mapper.writeValueAsString(Result.fail(403, "未登录或登录已失效，请重新登录")));
        return false;
    }
}