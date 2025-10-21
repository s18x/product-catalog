package com.catalog.config;

import com.catalog.model.CartItem;
import com.catalog.service.CartItemService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.ApplicationListener;
import org.springframework.session.Session;
import org.springframework.session.events.SessionDestroyedEvent;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class SessionDestroyedListener implements ApplicationListener<SessionDestroyedEvent> {

    private static final Logger log = LoggerFactory.getLogger(SessionDestroyedListener.class);
    private final CartItemService cartItemService;

    public SessionDestroyedListener(CartItemService cartItemService) {
        this.cartItemService = cartItemService;
    }

    @Override
    public void onApplicationEvent(SessionDestroyedEvent event) {
        Session session = event.getSession();

        if (session == null) {
            return;
        }

        Object userId = session.getAttribute("userId");
        Object cartObj = session.getAttribute("cart");

        if (userId != null && cartObj instanceof List<?>) {
            try {
                @SuppressWarnings("unchecked")
                List<CartItem> currentCart = (List<CartItem>) cartObj;
                List<CartItem> previousCart = cartItemService.getItemsForUser((String) userId);
                List<CartItem> cartItemsToRemove = previousCart.stream().filter(i -> !currentCart.contains(i)).toList();
                for (CartItem cartItem : currentCart) {
                    cartItemService.addOrUpdateItem(cartItem);
                }
                for (CartItem cartItem : cartItemsToRemove) {
                    cartItemService.deleteItem(cartItem);
                }
            } catch (ClassCastException e) {
                log.warn("Failed to archive cart for userId={}, cartList={}", userId, cartObj);
            }
        }
    }
}
