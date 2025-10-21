package com.catalog.aop;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.Signature;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class AdminAspectTest {

    @Mock
    private ProceedingJoinPoint pjp;

    @Mock
    private Signature signature;

    @Mock
    private HttpServletRequest request;

    @Mock
    private HttpSession session;

    private AdminAspect adminAspect;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        adminAspect = new AdminAspect();

        // Common mock setup for all tests to avoid NPE
        when(pjp.getSignature()).thenReturn(signature);
        when(signature.toShortString()).thenReturn("dummyMethod()");
    }

    @AfterEach
    void tearDown() throws Exception {
        RequestContextHolder.resetRequestAttributes();
    }

    @Test
    void shouldReturnUnauthorizedWhenSessionIsNull() throws Throwable {
        // given
        ServletRequestAttributes attrs = new ServletRequestAttributes(request);
        when(request.getSession(false)).thenReturn(null);
        RequestContextHolder.setRequestAttributes(attrs);

        // when
        Object result = adminAspect.checkLogin(pjp);

        // then
        assertInstanceOf(ResponseEntity.class, result);
        ResponseEntity<?> response = (ResponseEntity<?>) result;
        assertEquals(HttpStatus.UNAUTHORIZED, response.getStatusCode());
        assertEquals("Unauthenticated: Admin user required!", response.getBody());
        verify(pjp, never()).proceed();
    }

    @Test
    void shouldReturnUnauthorizedWhenUserIsNotAdmin() throws Throwable {
        // given
        ServletRequestAttributes attrs = new ServletRequestAttributes(request);
        when(request.getSession(false)).thenReturn(session);
        when(session.getAttribute("userId")).thenReturn("user123");
        RequestContextHolder.setRequestAttributes(attrs);

        // when
        Object result = adminAspect.checkLogin(pjp);

        // then
        assertInstanceOf(ResponseEntity.class, result);
        ResponseEntity<?> response = (ResponseEntity<?>) result;
        assertEquals(HttpStatus.UNAUTHORIZED, response.getStatusCode());
        assertEquals("Unauthenticated: Admin user required!", response.getBody());
        verify(pjp, never()).proceed();
    }

    @Test
    void shouldProceedWhenUserIsAdmin() throws Throwable {
        // given
        ServletRequestAttributes attrs = new ServletRequestAttributes(request);
        when(request.getSession(false)).thenReturn(session);
        when(session.getAttribute("userId")).thenReturn("admin");
        when(pjp.proceed()).thenReturn("success");
        RequestContextHolder.setRequestAttributes(attrs);

        // when
        Object result = adminAspect.checkLogin(pjp);

        // then
        assertEquals("success", result);
        verify(pjp, times(1)).proceed();
    }
}
