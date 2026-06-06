package com.uit.web_server.utils.logging;

import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.stereotype.Component;

import java.lang.reflect.Method;

@Aspect
@Component
@Slf4j
public class LogExecutionAspect {
    @Around("@annotation(LogExecution)")
    public Object log(ProceedingJoinPoint pjp) throws Throwable {
        String name = resolveName(pjp);
        log.info("[{}] started", name);
        try {
            Object result = pjp.proceed();
            log.info("[{}] completed", name);
            return result;
        } catch (Throwable throwable) {
            log.warn("[{}] failed: {}", name, throwable.getMessage());
            throw throwable;
        }
    }

    private String resolveName(ProceedingJoinPoint pjp) {
        Method method = ((MethodSignature) pjp.getSignature()).getMethod();
        LogExecution annotation = method.getAnnotation(LogExecution.class);
        if (annotation.value() != null && annotation.value().isBlank())
            return annotation.value();
        return method.getName();
    }
}
