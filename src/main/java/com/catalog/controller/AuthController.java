package com.catalog.controller;

import com.catalog.model.CartItem;
import com.catalog.service.CartItemService;
import jakarta.servlet.http.HttpSession;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.http.ResponseEntity;
import org.springframework.session.Session;
import org.springframework.session.SessionRepository;
import org.springframework.session.events.SessionDestroyedEvent;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final CartItemService cartItemService;
    private final SessionRepository<?> sessionRepository;
    private final ApplicationEventPublisher publisher;

    public AuthController(CartItemService cartItemService, SessionRepository<?> sessionRepository, ApplicationEventPublisher publisher) {
        this.cartItemService = cartItemService;
        this.sessionRepository = sessionRepository;
        this.publisher = publisher;
    }

    @PostMapping("/login")
    public ResponseEntity<String> login(@RequestParam String username, HttpSession session) {
        List<CartItem> cart = cartItemService.getItemsForUser(username);
        if (cart == null) {
            cart = new ArrayList<>();
        }
        session.setAttribute("userId", username);
        session.setAttribute("cart", cart);
        return ResponseEntity.ok("logged-in");
    }

    @PostMapping("/logout")
    public ResponseEntity<String> logout(HttpSession httpSession) {
        String sessionId = httpSession.getId();
        Session session = sessionRepository.findById(sessionId);
        if (session != null) {
            sessionRepository.deleteById(sessionId);
            publisher.publishEvent(new SessionDestroyedEvent(sessionId, session));
        }
        httpSession.invalidate();
        return ResponseEntity.ok("logged-out");
    }
}
