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

class LoginAspectTest {

    @Mock
    private ProceedingJoinPoint pjp;

    @Mock
    private Signature signature;

    @Mock
    private HttpServletRequest request;

    @Mock
    private HttpSession session;

    private LoginAspect loginAspect;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        loginAspect = new LoginAspect();

        // Common setup to prevent NPE in logs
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
        Object result = loginAspect.checkLogin(pjp);

        // then
        assertInstanceOf(ResponseEntity.class, result);
        ResponseEntity<?> response = (ResponseEntity<?>) result;
        assertEquals(HttpStatus.UNAUTHORIZED, response.getStatusCode());
        assertEquals("Unauthenticated: Please log in first!", response.getBody());
        verify(pjp, never()).proceed();
    }

    @Test
    void shouldReturnUnauthorizedWhenUserIdIsNull() throws Throwable {
        // given
        ServletRequestAttributes attrs = new ServletRequestAttributes(request);
        when(request.getSession(false)).thenReturn(session);
        when(session.getAttribute("userId")).thenReturn(null);
        RequestContextHolder.setRequestAttributes(attrs);

        // when
        Object result = loginAspect.checkLogin(pjp);

        // then
        assertInstanceOf(ResponseEntity.class, result);
        ResponseEntity<?> response = (ResponseEntity<?>) result;
        assertEquals(HttpStatus.UNAUTHORIZED, response.getStatusCode());
        assertEquals("Unauthenticated: Please log in first!", response.getBody());
        verify(pjp, never()).proceed();
    }

    @Test
    void shouldProceedWhenUserIsLoggedIn() throws Throwable {
        // given
        ServletRequestAttributes attrs = new ServletRequestAttributes(request);
        when(request.getSession(false)).thenReturn(session);
        when(session.getAttribute("userId")).thenReturn("someUser");
        when(pjp.proceed()).thenReturn("success");
        RequestContextHolder.setRequestAttributes(attrs);

        // when
        Object result = loginAspect.checkLogin(pjp);

        // then
        assertEquals("success", result);
        verify(pjp, times(1)).proceed();
    }
}
