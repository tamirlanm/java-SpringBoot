package com.example.sis3.aspect;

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

    @Around("execution(public * com.example.sis3.service..*(..))")
    public Object logExecutionTime(
            ProceedingJoinPoint joinPoint
    ) throws Throwable {

        String method = joinPoint
                .getSignature()
                .toShortString();

        long start = System.nanoTime();

        log.info("Executing {}", method);

        try {

            return joinPoint.proceed();

        } catch (Throwable exception) {

            log.warn(
                    "Method {} failed: {}",
                    method,
                    exception.getMessage()
            );

            throw exception;

        } finally {

            long duration =
                    (System.nanoTime() - start) / 1_000_000;

            log.info(
                    "Method {} finished in {} ms",
                    method,
                    duration
            );
        }
    }
}