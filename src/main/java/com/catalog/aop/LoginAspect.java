package com.catalog.aop;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

@Aspect
@Component
public class LoginAspect {

    private static final Logger log = LoggerFactory.getLogger(LoginAspect.class);

    @Around("@within(com.catalog.aop.LoginRequired) || @annotation(com.catalog.aop.LoginRequired)")
    public Object checkLogin(ProceedingJoinPoint pjp) throws Throwable {
        HttpServletRequest request = ((ServletRequestAttributes) RequestContextHolder.currentRequestAttributes()).getRequest();
        HttpSession session = request.getSession(false);

        if (session == null || session.getAttribute("userId") == null) {
            log.warn("Blocked unauthenticated access to {}", pjp.getSignature().toShortString());
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Unauthenticated: Please log in first!");
        }

        return pjp.proceed();
    }
}
