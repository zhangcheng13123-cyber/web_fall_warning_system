package com.hzu.fallguard.interceptor;

import com.alibaba.fastjson.JSON;
import com.hzu.fallguard.dto.Result;
import com.hzu.fallguard.entity.SysUser;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.springframework.web.servlet.HandlerInterceptor;

import java.util.Set;

/**
 * 登录拦截器：基于 Session 校验登录态与角色权限，未登录时接口返回 401、页面跳转登录页。
 */
public class AuthInterceptor implements HandlerInterceptor {

    public static final String SESSION_USER = "LOGIN_USER";

    /** 仅管理员可访问的接口前缀（用户管理、操作日志）。 */
    private static final Set<String> ADMIN_ONLY_API = Set.of("/api/user", "/api/log");

    /** 仅管理员可访问的页面路径。 */
    private static final Set<String> ADMIN_ONLY_PAGE = Set.of("/user", "/log");

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler)
            throws Exception {
        HttpSession session = request.getSession(false);
        SysUser user = session != null && session.getAttribute(SESSION_USER) instanceof SysUser
                ? (SysUser) session.getAttribute(SESSION_USER) : null;
        if (user == null) {
            if (request.getRequestURI().startsWith(request.getContextPath() + "/api/")) {
                response.setContentType("application/json;charset=UTF-8");
                response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                response.getWriter().write(JSON.toJSONString(Result.fail(Result.CODE_UNAUTHORIZED, "未登录或会话已过期")));
                return false;
            }
            response.sendRedirect(request.getContextPath() + "/login");
            return false;
        }

        String uri = request.getRequestURI().substring(request.getContextPath().length());
        if (isAdminOnly(uri) && !"ADMIN".equals(user.getRoleCode())) {
            if (uri.startsWith("/api/")) {
                response.setContentType("application/json;charset=UTF-8");
                response.setStatus(HttpServletResponse.SC_FORBIDDEN);
                response.getWriter().write(JSON.toJSONString(Result.fail(Result.CODE_FORBIDDEN, "当前角色无权访问该功能")));
                return false;
            }
            response.sendError(HttpServletResponse.SC_FORBIDDEN, "当前角色无权访问该功能");
            return false;
        }
        return true;
    }

    private boolean isAdminOnly(String uri) {
        for (String prefix : ADMIN_ONLY_API) {
            if (uri.equals(prefix) || uri.startsWith(prefix + "/")) {
                return true;
            }
        }
        return ADMIN_ONLY_PAGE.contains(uri);
    }
}
