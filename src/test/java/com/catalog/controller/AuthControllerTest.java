package com.catalog.controller;

import com.catalog.model.CartItem;
import com.catalog.service.CartItemService;
import jakarta.servlet.http.HttpSession;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.http.ResponseEntity;
import org.springframework.session.Session;
import org.springframework.session.SessionRepository;
import org.springframework.session.events.SessionDestroyedEvent;
import org.springframework.context.ApplicationEventPublisher;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class AuthControllerTest {

    @Mock
    private CartItemService cartItemService;

    @Mock
    private SessionRepository<Session> sessionRepository;

    @Mock
    private ApplicationEventPublisher publisher;

    @Mock
    private HttpSession httpSession;

    private AuthController authController;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        authController = new AuthController(cartItemService, sessionRepository, publisher);
    }

    @Test
    void loginShouldSetSessionAttributesAndReturnLoggedIn() {
        // given
        String username = "user1";
        List<CartItem> cartItems = new ArrayList<>();
        cartItems.add(new CartItem("user1", "sku1", "Item1", "Desc1", 1, null));
        when(cartItemService.getItemsForUser(username)).thenReturn(cartItems);

        // when
        ResponseEntity<String> response = authController.login(username, httpSession);

        // then
        assertEquals(200, response.getStatusCode().value());
        assertEquals("logged-in", response.getBody());

        verify(httpSession).setAttribute("userId", username);
        verify(httpSession).setAttribute("cart", cartItems);
        verify(cartItemService, times(1)).getItemsForUser(username);
    }

    @Test
    void loginShouldInitializeEmptyCartIfNull() {
        // given
        String username = "user2";
        when(cartItemService.getItemsForUser(username)).thenReturn(null);

        // when
        ResponseEntity<String> response = authController.login(username, httpSession);

        // then
        assertEquals(200, response.getStatusCode().value());
        assertEquals("logged-in", response.getBody());

        verify(httpSession).setAttribute(eq("userId"), eq(username));
        verify(httpSession).setAttribute(eq("cart"), any(List.class));
        verify(cartItemService, times(1)).getItemsForUser(username);
    }

    @Test
    void logoutShouldDeleteSessionPublishEventAndInvalidateHttpSession() {
        // given
        String sessionId = "sess123";
        when(httpSession.getId()).thenReturn(sessionId);

        Session mockSession = mock(Session.class);
        when(sessionRepository.findById(sessionId)).thenReturn(mockSession);

        // when
        ResponseEntity<String> response = authController.logout(httpSession);

        // then
        assertEquals(200, response.getStatusCode().value());
        assertEquals("logged-out", response.getBody());

        verify(sessionRepository).findById(sessionId);
        verify(sessionRepository).deleteById(sessionId);
        verify(publisher).publishEvent(any(SessionDestroyedEvent.class));
        verify(httpSession).invalidate();
    }

    @Test
    void logoutShouldHandleNonExistingSessionGracefully() {
        // given
        String sessionId = "sess123";
        when(httpSession.getId()).thenReturn(sessionId);
        when(sessionRepository.findById(sessionId)).thenReturn(null);

        // when
        ResponseEntity<String> response = authController.logout(httpSession);

        // then
        assertEquals(200, response.getStatusCode().value());
        assertEquals("logged-out", response.getBody());

        verify(sessionRepository).findById(sessionId);
        verify(sessionRepository, never()).deleteById(any());
        verify(publisher, never()).publishEvent(any());
        verify(httpSession).invalidate();
    }
}
