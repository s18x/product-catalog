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
public class AdminAspect {

    private static final Logger log = LoggerFactory.getLogger(AdminAspect.class);

    @Around("@within(com.catalog.aop.AdminRequired) || @annotation(com.catalog.aop.AdminRequired)")
    public Object checkLogin(ProceedingJoinPoint pjp) throws Throwable {
        HttpServletRequest request = ((ServletRequestAttributes) RequestContextHolder.currentRequestAttributes()).getRequest();
        HttpSession session = request.getSession(false);

        if (session == null || !"admin".equals(session.getAttribute("userId"))) {
            log.warn("Blocked unauthenticated access to {}", pjp.getSignature().toShortString());
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Unauthenticated: Admin user required!");
        }

        return pjp.proceed();
    }
}
