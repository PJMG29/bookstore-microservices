package com.example.bookstore.aop;

import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.stereotype.Component;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import java.util.Arrays;

/**
 * LoggingAspect.java - this is AOP (Aspect-Oriented Programming) in
 * action. Instead of manually writing "log the start, log the end, log
 * how long it took" inside EVERY single method of BookServiceImpl (which
 * would be repetitive and easy to forget), we write that logic ONCE here,
 * and Spring automatically "wraps" it around every method that matches
 * our @Around rule below.
 *
 * This is called a "cross-cutting concern" - logging isn't really part of
 * the actual business logic (creating a book, deleting a book), it just
 * needs to happen alongside ALL of it. AOP lets us keep that concern
 * completely separate from the business code itself.
 */
@Aspect      // marks this class as containing AOP logic
@Component   // registers it as a Spring bean so it actually gets applied
public class LoggingAspect {

    // A standard SLF4J logger - this is what actually prints to your
    // console (or writes to a log file in a real deployment).
    private static final Logger logger = LoggerFactory.getLogger(LoggingAspect.class);

    // The "pointcut expression" below tells Spring EXACTLY which methods
    // this aspect should wrap around:
    //   execution(...)                  -> match based on method execution
    //   *                                -> any return type
    //   com.example.bookstore.service..* -> any class inside the service
    //                                        package (and subpackages)
    //   .*(..)                          -> any method name, with any
    //                                        number/type of arguments
    //
    // In plain English: "wrap EVERY method in EVERY class inside the
    // service package." That's why we didn't need to add any logging
    // code by hand inside BookServiceImpl itself - this single rule
    // covers all of it automatically, and will keep covering it even as
    // you add more service classes later (UserService, OrderService, etc.
    // in future steps).
    @Around("execution(* com.example.bookstore.service..*(..))")
    public Object logExecutionTime(ProceedingJoinPoint joinPoint) throws Throwable {
        // Grab the method name and its arguments purely for logging
        // purposes - joinPoint carries metadata about whatever method
        // is currently being intercepted.
        String methodName = joinPoint.getSignature().toShortString();
        Object[] args = joinPoint.getArgs();

        long startTime = System.currentTimeMillis();
        logger.info("Entering: {} with arguments: {}", methodName, Arrays.toString(args));

        try {
            // joinPoint.proceed() is the crucial line - it actually RUNS
            // the real method (e.g. createBook(...)) that this aspect is
            // wrapping around. Everything above this line runs BEFORE the
            // real method executes; everything below runs AFTER it
            // returns. Skipping this call entirely would mean the real
            // method body never runs at all - a common AOP mistake worth
            // knowing about.
            Object result = joinPoint.proceed();

            long duration = System.currentTimeMillis() - startTime;
            logger.info("Exiting: {} - completed in {} ms", methodName, duration);

            return result;
        } catch (Throwable ex) {
            // If the wrapped method throws an exception, we still want to
            // log that it failed (and how long it took before failing)
            // before letting the exception continue propagating upward -
            // "throw ex" at the end re-throws it so GlobalExceptionHandler
            // still gets to handle it normally.
            long duration = System.currentTimeMillis() - startTime;
            logger.error("Exception in: {} after {} ms - {}", methodName, duration, ex.getMessage());
            throw ex;
        }
    }
}
