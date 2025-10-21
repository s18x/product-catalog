package com.catalog.config;

import com.catalog.model.CartItem;
import com.catalog.service.CartItemService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.session.Session;
import org.springframework.session.events.SessionDestroyedEvent;

import java.math.BigDecimal;
import java.util.List;

import static org.mockito.Mockito.*;

class SessionDestroyedListenerTest {

    @Mock
    private CartItemService cartItemService;

    @Mock
    private Session session;

    private SessionDestroyedListener listener;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        listener = new SessionDestroyedListener(cartItemService);
    }

    @Test
    void shouldDoNothingIfSessionIsNull() {
        SessionDestroyedEvent event = mock(SessionDestroyedEvent.class);
        when(event.getSession()).thenReturn(null);

        listener.onApplicationEvent(event);

        verifyNoInteractions(cartItemService);
    }

    @Test
    void shouldDoNothingIfUserIdIsNull() {
        SessionDestroyedEvent event = mock(SessionDestroyedEvent.class);
        when(event.getSession()).thenReturn(session);
        when(session.getAttribute("userId")).thenReturn(null);

        listener.onApplicationEvent(event);

        verifyNoInteractions(cartItemService);
    }

    @Test
    void shouldDoNothingIfCartIsNotAList() {
        SessionDestroyedEvent event = mock(SessionDestroyedEvent.class);
        when(event.getSession()).thenReturn(session);
        when(session.getAttribute("userId")).thenReturn("user1");
        when(session.getAttribute("cart")).thenReturn("notAList");

        listener.onApplicationEvent(event);

        verifyNoInteractions(cartItemService);
    }

    @Test
    void shouldAddUpdateAndDeleteItemsCorrectly() {
        SessionDestroyedEvent event = mock(SessionDestroyedEvent.class);
        when(event.getSession()).thenReturn(session);
        when(session.getAttribute("userId")).thenReturn("user1");

        // Create items with userId and productSku so equals() works
        CartItem item1 = new CartItem("user1", "sku1", "Item1", "Desc1", 1, BigDecimal.TEN);
        CartItem item2 = new CartItem("user1", "sku2", "Item2", "Desc2", 2, BigDecimal.valueOf(20));
        CartItem item3 = new CartItem("user1", "sku3", "Item3", "Desc3", 3, BigDecimal.valueOf(30));

        List<CartItem> currentCart = List.of(item1, item2);
        List<CartItem> previousCart = List.of(item2, item3);

        when(session.getAttribute("cart")).thenReturn(currentCart);
        when(cartItemService.getItemsForUser("user1")).thenReturn(previousCart);

        listener.onApplicationEvent(event);

        // Add/update calls
        verify(cartItemService, times(1)).addOrUpdateItem(item1);
        verify(cartItemService, times(1)).addOrUpdateItem(item2);

        // Delete calls
        verify(cartItemService, times(1)).deleteItem(item3);
    }

    @Test
    void shouldLogWarningOnClassCastException() {
        SessionDestroyedEvent event = mock(SessionDestroyedEvent.class);
        when(event.getSession()).thenReturn(session);
        when(session.getAttribute("userId")).thenReturn("user1");

        when(session.getAttribute("cart")).thenReturn(42);

        listener.onApplicationEvent(event);

        verifyNoInteractions(cartItemService);
    }
}
