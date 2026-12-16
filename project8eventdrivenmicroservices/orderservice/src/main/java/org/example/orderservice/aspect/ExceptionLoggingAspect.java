package org.example.orderservice.aspect;

import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.AfterThrowing;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.stereotype.Component;

@Aspect
@Component
@Slf4j
/**
 * Logs exceptions thrown by order-service package implementations.
 */
public class ExceptionLoggingAspect {
    @AfterThrowing(pointcut = "execution(* org.example.orderservice.service..*(..))", throwing = "exception")
    /**
     * Writes the intercepted method and exception details to the application log.
     *
     * @param joinPoint intercepted method join point
     * @param exception throwable thrown by the method
     */
    public void logException(JoinPoint joinPoint, Throwable exception) {
        log.error("Exception in method: {} | Error: {}", joinPoint.getSignature().toShortString(), exception.getMessage());
    }
}
