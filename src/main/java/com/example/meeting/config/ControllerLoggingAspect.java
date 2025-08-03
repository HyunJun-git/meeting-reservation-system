package com.example.meeting.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import jakarta.servlet.http.HttpServletRequest;
import java.util.Arrays;

@Aspect
@Component
@Slf4j
public class ControllerLoggingAspect {

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Around("@annotation(org.springframework.web.bind.annotation.RequestMapping) || @annotation(org.springframework.web.bind.annotation.GetMapping) || @annotation(org.springframework.web.bind.annotation.PostMapping) || @annotation(org.springframework.web.bind.annotation.PutMapping) || @annotation(org.springframework.web.bind.annotation.DeleteMapping)")
    public Object logControllerRequest(ProceedingJoinPoint joinPoint) throws Throwable {
        HttpServletRequest request = ((ServletRequestAttributes) RequestContextHolder.currentRequestAttributes()).getRequest();

        Object[] args = joinPoint.getArgs();
        if (args.length > 0) {
            for (int i = 0; i < args.length; i++) {
                if (args[i] != null) {
                    try {
                        String jsonParam = objectMapper.writeValueAsString(args[i]);
                        log.info("URI: {} '{}', Parameter: {}", request.getMethod(), request.getRequestURI(),jsonParam);
                    } catch (Exception e) {
                        log.info("URI: {} '{}', Parameter: {}", request.getMethod(), request.getRequestURI(),args[i]);
                    }
                } else {
                    log.info("URI: {} '{}', Parameter: null", request.getMethod(), request.getRequestURI());
                }
            }
        } else {
            log.info("URI: {} '{}', Parameter: 없음", request.getMethod(), request.getRequestURI());
        }
        
        // 원본 메서드 실행
        return joinPoint.proceed();
    }
} 