package com.jade.aspect;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import java.util.Arrays;

@Aspect
@Component
public class LoggingAspect {
    
    private static final Logger logger = LoggerFactory.getLogger(LoggingAspect.class);
    private final ObjectMapper objectMapper = new ObjectMapper();
    
    @Pointcut("execution(* com.jade.controller..*(..)) && !execution(* com.jade.controller.FileUploadController.uploadImage(..))")
    public void controllerMethods() {}
    
    @Around("controllerMethods()")
    public Object logAround(ProceedingJoinPoint joinPoint) throws Throwable {
        String className = joinPoint.getTarget().getClass().getSimpleName();
        String methodName = joinPoint.getSignature().getName();
        
        // Log input parameters (excluding MultipartFile)
        Object[] args = joinPoint.getArgs();
        String params = Arrays.stream(args)
                .filter(arg -> !(arg instanceof MultipartFile))
                .map(this::objectToJson)
                .reduce((a, b) -> a + ", " + b)
                .orElse("");
        
        logger.info("{}::{} - 入参: [{}]", className, methodName, params);
        
        long startTime = System.currentTimeMillis();
        Object result;
        
        try {
            result = joinPoint.proceed();
            long executionTime = System.currentTimeMillis() - startTime;
            
            // Log return value
            String returnValue = objectToJson(result);
            logger.info("{}::{} - 出参: [{}], 执行时间: {}ms", 
                    className, methodName, returnValue, executionTime);
            
            return result;
        } catch (Exception e) {
            long executionTime = System.currentTimeMillis() - startTime;
            logger.error("{}::{} - 异常: {}, 执行时间: {}ms", 
                    className, methodName, e.getMessage(), executionTime);
            throw e;
        }
    }
    
    private String objectToJson(Object obj) {
        try {
            if (obj == null) {
                return "null";
            }
            if (obj instanceof String || obj instanceof Number || obj instanceof Boolean) {
                return obj.toString();
            }
            return objectMapper.writeValueAsString(obj);
        } catch (Exception e) {
            return obj.toString();
        }
    }
}