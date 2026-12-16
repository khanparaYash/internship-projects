package org.example.orderservice.aspect;

import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.AfterReturning;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.stereotype.Component;

@Aspect
@Component
@Slf4j
/**
 * Logs successful executions of methods annotated with {@link Auditable}.
 */
public class AuditAspect {
    @AfterReturning("@annotation(auditable)")
    /**
     * Writes an audit success entry for an annotated method.
     *
     * @param joinPoint intercepted method join point
     * @param auditable audit annotation found on the method
     */
    public void auditAction(JoinPoint joinPoint, Auditable auditable) {
        log.info("AUDIT | Action: {} | Method: {} | Status: SUCCESS", auditable.action(), joinPoint.getSignature().toShortString());
    }
}
