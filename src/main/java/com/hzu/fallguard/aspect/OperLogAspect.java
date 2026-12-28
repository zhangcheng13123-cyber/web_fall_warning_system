package com.hzu.fallguard.aspect;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.serializer.PropertyFilter;
import com.hzu.fallguard.dto.LoginForm;
import com.hzu.fallguard.entity.OperationLog;
import com.hzu.fallguard.entity.SysUser;
import com.hzu.fallguard.interceptor.AuthInterceptor;
import com.hzu.fallguard.mapper.OperationLogMapper;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import org.apache.commons.lang3.StringUtils;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.Set;

/**
 * 操作日志切面：环绕通知记录操作人、请求方法、参数、来源IP与耗时并落库。
 */
@Aspect
@Component
public class OperLogAspect {

    private static final Logger log = LoggerFactory.getLogger(OperLogAspect.class);
    private static final int MAX_PARAM_LENGTH = 500;
    private static final Set<String> SENSITIVE_FIELDS = Set.of("password", "passwordHash", "captcha", "captchaKey");

    @Autowired
    private OperationLogMapper operationLogMapper;

    @Around("@annotation(operLog)")
    public Object around(ProceedingJoinPoint joinPoint, OperLog operLog) throws Throwable {
        long begin = System.currentTimeMillis();
        try {
            return joinPoint.proceed();
        } finally {
            saveLog(joinPoint, operLog.value(), System.currentTimeMillis() - begin);
        }
    }

    private void saveLog(ProceedingJoinPoint joinPoint, String operation, long costMs) {
        try {
            HttpServletRequest request = currentRequest();
            if (request == null) {
                return;
            }
            OperationLog record = new OperationLog();
            record.setOperation(operation);
            record.setMethod(request.getMethod() + " " + request.getRequestURI());
            record.setParams(buildParams(joinPoint.getArgs()));
            record.setIp(resolveIp(request));
            record.setCostMs((int) costMs);
            record.setCreateTime(LocalDateTime.now());

            SysUser user = currentUser(request);
            if (user != null) {
                record.setUserId(user.getId());
                record.setUsername(user.getUsername());
            } else {
                record.setUsername(resolveUsername(joinPoint.getArgs()));
            }
            operationLogMapper.insert(record);
        } catch (Exception e) {
            log.warn("操作日志落库失败: {}", e.getMessage());
        }
    }

    private HttpServletRequest currentRequest() {
        ServletRequestAttributes attributes =
                (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        return attributes == null ? null : attributes.getRequest();
    }

    private SysUser currentUser(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session == null) {
            return null;
        }
        Object value = session.getAttribute(AuthInterceptor.SESSION_USER);
        return value instanceof SysUser ? (SysUser) value : null;
    }

    private String resolveUsername(Object[] args) {
        if (args != null) {
            for (Object arg : args) {
                if (arg instanceof LoginForm form && StringUtils.isNotBlank(form.getUsername())) {
                    return form.getUsername();
                }
            }
        }
        return "anonymous";
    }

    private String buildParams(Object[] args) {
        if (args == null || args.length == 0) {
            return "{}";
        }
        try {
            Object[] logged = Arrays.stream(args)
                    .filter(arg -> !(arg instanceof HttpSession) && !(arg instanceof HttpServletRequest))
                    .toArray();
            if (logged.length == 0) {
                return "{}";
            }
            String json = JSON.toJSONString(logged, (PropertyFilter) (object, name, value) ->
                    !SENSITIVE_FIELDS.contains(name));
            return StringUtils.abbreviate(json, MAX_PARAM_LENGTH);
        } catch (Exception e) {
            return "{}";
        }
    }

    private String resolveIp(HttpServletRequest request) {
        String forwarded = request.getHeader("X-Forwarded-For");
        if (StringUtils.isNotBlank(forwarded)) {
            return StringUtils.substringBefore(forwarded, ",").trim();
        }
        return request.getRemoteAddr();
    }
}
