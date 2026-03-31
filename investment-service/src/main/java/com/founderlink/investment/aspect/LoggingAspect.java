package com.founderlink.investment.aspect;

import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.AfterReturning;
import org.aspectj.lang.annotation.AfterThrowing;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

/**
 * AOP Logging Aspect for Investment Service
 * Automatically logs all method entry, exit and exceptions
 */
@Aspect
@Component
public class LoggingAspect {

    private static final Logger logger =
        LoggerFactory.getLogger(LoggingAspect.class);

    /**
     * Logs before every method execution
     */
    @Before("execution(* com.founderlink.investment..*(..))")
    public void logBefore(JoinPoint joinPoint) {
        logger.info("Started : {} with arguments: {}",
            joinPoint.getSignature().getName(),
            joinPoint.getArgs());
    }

    /**
     * Logs after successful method execution
     */
    @AfterReturning(
        pointcut = "execution(* com.founderlink.investment..*(..))",
        returning = "result")
    public void logAfter(JoinPoint joinPoint, Object result) {
        logger.info("Completed : {} with result: {}",
            joinPoint.getSignature().getName(),
            result);
    }

    /**
     * Logs when exception is thrown
     */
    @AfterThrowing(
        pointcut = "execution(* com.founderlink.investment..*(..))",
        throwing = "ex")
    public void logException(JoinPoint joinPoint, Exception ex) {
        logger.error("Exception in {} : {}",
            joinPoint.getSignature().getName(),
            ex.getMessage());
    }
}