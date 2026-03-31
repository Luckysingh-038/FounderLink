package com.founderlink.notification.aspect;

import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.AfterReturning;
import org.aspectj.lang.annotation.AfterThrowing;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

/**
 * AOP Logging Aspect for Notification Service
 */
@Aspect
@Component
public class LoggingAspect {

    private static final Logger logger =
        LoggerFactory.getLogger(LoggingAspect.class);

    @Before("execution(* com.founderlink.notification..*(..))")
    public void logBefore(JoinPoint joinPoint) {
        logger.info("Started : {} with arguments: {}",
            joinPoint.getSignature().getName(),
            joinPoint.getArgs());
    }

    @AfterReturning(
        pointcut = "execution(* com.founderlink.notification..*(..))",
        returning = "result")
    public void logAfter(JoinPoint joinPoint, Object result) {
        logger.info("Completed : {} with result: {}",
            joinPoint.getSignature().getName(),
            result);
    }

    @AfterThrowing(
        pointcut = "execution(* com.founderlink.notification..*(..))",
        throwing = "ex")
    public void logException(JoinPoint joinPoint, Exception ex) {
        logger.error("Exception in {} : {}",
            joinPoint.getSignature().getName(),
            ex.getMessage());
    }
}