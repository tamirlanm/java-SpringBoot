package com.example.practice5.aspect;

import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Aspect
@Component
public class LoggingAspect {

    private static final Logger log =
            LoggerFactory.getLogger(LoggingAspect.class);

    @Around("@within(org.springframework.stereotype.Service)")
    public Object logExecutionTime(ProceedingJoinPoint joinPoint)
            throws Throwable {

        String method = joinPoint.getSignature().toShortString();

        long start = System.nanoTime();

        log.info("START: {}", method);

        try {
            Object result = joinPoint.proceed();

            log.info("SUCCESS: {}", method);

            return result;

        } catch (Throwable ex) {
            log.error("ERROR: {} - {}", method, ex.getMessage());
            throw ex;

        } finally {
            long duration = System.nanoTime() - start;

            log.info("TIME: {} executed in {} ms",
                    method, duration / 1_000_000.0);
        }
    }
}