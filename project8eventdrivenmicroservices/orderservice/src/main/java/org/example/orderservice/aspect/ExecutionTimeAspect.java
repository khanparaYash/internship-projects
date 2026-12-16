package org.example.orderservice.aspect;

import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.stereotype.Component;

@Aspect
@Component
@Slf4j
/**
 * Measures and logs execution time for order-service methods.
 */
public class ExecutionTimeAspect {

    @Around("execution(* org.example.orderservice.service..*(..))")
    //("execution(returnType PackageName inThatPackageAndSubPackage Methods (MethodArguments))")
    /**
     * Executes a service method and logs elapsed time in milliseconds.
     *
     * @param joinPoint intercepted service method
     * @return the method's return value
     * @throws Throwable rethrows the intercepted method failure
     */
    public Object monitorExecutionTime(ProceedingJoinPoint joinPoint) throws Throwable {

        long startTime = System.nanoTime();
        try {
            return joinPoint.proceed();
        } finally {

            long executionTime = (System.nanoTime() - startTime) / 1_000_000;

            log.info("Method: {} | Execution Time: {} ms", joinPoint.getSignature().toShortString(), executionTime);
        }
    }

}
