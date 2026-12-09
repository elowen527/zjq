package com.example.damai0213zjq.aspect;

import com.example.damai0213zjq.common.LoginUser;
import com.example.damai0213zjq.common.UserContext;
import com.example.damai0213zjq.entity.SysLog;
import com.example.damai0213zjq.mapper.SysLogMapper;
import com.example.damai0213zjq.util.IpUtil;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.stereotype.Component;
import org.springframework.validation.BindingResult;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.stream.Collectors;

/**
 * AOP 操作日志切面：自动记录后台增删改操作。
 */
@Slf4j
@Aspect
@Component
@RequiredArgsConstructor
public class OpLogAspect {

    private final SysLogMapper sysLogMapper;
    private final ObjectMapper objectMapper;

    @Around("@annotation(opLog)")
    public Object around(ProceedingJoinPoint joinPoint, OpLog opLog) throws Throwable {
        long start = System.currentTimeMillis();
        boolean success = true;
        try {
            return joinPoint.proceed();
        } catch (Throwable e) {
            success = false;
            throw e;
        } finally {
            saveLog(joinPoint, opLog, success, System.currentTimeMillis() - start);
        }
    }

    private void saveLog(ProceedingJoinPoint joinPoint, OpLog opLog, boolean success, long costTime) {
        try {
            SysLog sysLog = new SysLog();
            LoginUser loginUser = UserContext.get();
            sysLog.setUsername(loginUser == null ? "anonymous" : loginUser.getUsername());
            sysLog.setOperation(opLog.value());
            sysLog.setMethod(joinPoint.getSignature().toShortString());
            sysLog.setCostTime(costTime);
            sysLog.setStatus(success ? 1 : 0);
            sysLog.setCreateTime(LocalDateTime.now());

            ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
            if (attributes != null) {
                HttpServletRequest request = attributes.getRequest();
                sysLog.setRequestUri(request.getRequestURI());
                sysLog.setIp(IpUtil.getIp(request));
            }
            sysLog.setParams(buildParams(joinPoint.getArgs()));
            sysLogMapper.insert(sysLog);
        } catch (Exception e) {
            log.warn("操作日志记录失败", e);
        }
    }

    private String buildParams(Object[] args) {
        if (args == null || args.length == 0) {
            return "";
        }
        String result;
        try {
            Object[] filtered = Arrays.stream(args)
                    .filter(arg -> arg != null
                            && !(arg instanceof MultipartFile)
                            && !(arg instanceof HttpServletRequest)
                            && !(arg instanceof HttpServletResponse)
                            && !(arg instanceof BindingResult))
                    .toArray();
            result = objectMapper.writeValueAsString(filtered);
        } catch (Exception e) {
            result = Arrays.stream(args)
                    .filter(arg -> arg != null && !(arg instanceof MultipartFile))
                    .map(String::valueOf)
                    .collect(Collectors.joining(","));
        }
        return result.length() > 1000 ? result.substring(0, 1000) : result;
    }
}
