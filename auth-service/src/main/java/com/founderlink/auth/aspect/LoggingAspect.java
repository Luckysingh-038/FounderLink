package com.founderlink.auth.aspect;

import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.AfterReturning;
import org.aspectj.lang.annotation.AfterThrowing;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

/**
 * AOP Logging Aspect for Auth Service
 * Excludes security filters to avoid proxy conflicts
 */
@Aspect
@Component
public class LoggingAspect {

    private static final Logger logger =
        LoggerFactory.getLogger(LoggingAspect.class);

    // Only apply to service and controller layers
    // Excludes security filters
    private static final String POINTCUT =
        "execution(* com.founderlink.auth.service..*(..)) || " +
        "execution(* com.founderlink.auth.controller..*(..)) || " +
        "execution(* com.founderlink.auth.repository..*(..))";

    @Before(POINTCUT)
    public void logBefore(JoinPoint joinPoint) {
        logger.info("Started : {} with arguments: {}",
            joinPoint.getSignature().getName(),
            joinPoint.getArgs());
    }

    @AfterReturning(pointcut = POINTCUT, returning = "result")
    public void logAfter(JoinPoint joinPoint, Object result) {
        logger.info("Completed : {} with result: {}",
            joinPoint.getSignature().getName(),
            result);
    }

    @AfterThrowing(pointcut = POINTCUT, throwing = "ex")
    public void logException(JoinPoint joinPoint, Exception ex) {
        logger.error("Exception in {} : {}",
            joinPoint.getSignature().getName(),
            ex.getMessage());
    }
}