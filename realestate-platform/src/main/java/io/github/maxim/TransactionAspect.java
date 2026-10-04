package io.github.maxim;

import org.aspectj.lang.annotation.Aspect;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.ProceedingJoinPoint;


@Aspect
@Component
public class TransactionAspect {

    private final ConnectionHolder connectionHolder;

    @Autowired
    public TransactionAspect(ConnectionHolder connectionHolder) {
        this.connectionHolder = connectionHolder;
    }

    @Around("@annotation(io.github.maxim.Transaction)")
    public Object around(ProceedingJoinPoint joinPoint) throws Throwable {
        connectionHolder.startTransaction();
        try {
            Object result = joinPoint.proceed();
            connectionHolder.commit();
            System.out.println("around TransactionAspect: " + joinPoint.getSignature().toShortString() + " commit\n");
            return result;
        } catch (RuntimeException e) {
            System.out.println("around TransactionAspect: " + joinPoint.getSignature().toShortString() + " rollback\n");
            connectionHolder.rollback();

            
            throw e;
        }
    }
}
