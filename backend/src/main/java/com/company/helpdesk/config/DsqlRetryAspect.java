package com.company.helpdesk.config;

import java.sql.SQLException;
import java.util.concurrent.ThreadLocalRandom;

import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.transaction.support.TransactionSynchronizationManager;

/**
 * DSQL doesn't lock rows. If two people change the same row at once, the second save fails with
 * SQLSTATE 40001 and should simply be tried again. This runs each service method up to 5 times.
 */
@Aspect
@Component
@Order(Ordered.HIGHEST_PRECEDENCE)   // outside @Transactional, so every try gets a new transaction
public class DsqlRetryAspect {

    private static final Logger log = LoggerFactory.getLogger(DsqlRetryAspect.class);
    private static final int MAX_ATTEMPTS = 5;

    @Around("within(com.company.helpdesk.service..*) && ("
            + "@annotation(org.springframework.transaction.annotation.Transactional) || "
            + "@within(org.springframework.transaction.annotation.Transactional))")
    public Object retryOnConflict(ProceedingJoinPoint method) throws Throwable {
        // Already inside a transaction: the outermost method does the retrying
        if (TransactionSynchronizationManager.isActualTransactionActive()) {
            return method.proceed();
        }
        for (int attempt = 1; ; attempt++) {
            try {
                return method.proceed();
            } catch (RuntimeException ex) {
                if (attempt == MAX_ATTEMPTS || !isConflict(ex)) {
                    throw ex;
                }
                log.info("Save conflict in {}, retrying (attempt {} failed)", method.getSignature().getName(), attempt);
                // Wait a short random time so the two requests don't collide again
                Thread.sleep(ThreadLocalRandom.current().nextLong(50, 100L << attempt));
            }
        }
    }

    // Spring and Hibernate wrap the database error, so look through the causes
    private static boolean isConflict(Throwable ex) {
        for (Throwable cause = ex; cause != null; cause = cause.getCause()) {
            if (cause instanceof SQLException sql && "40001".equals(sql.getSQLState())) {
                return true;
            }
        }
        return false;
    }
}
