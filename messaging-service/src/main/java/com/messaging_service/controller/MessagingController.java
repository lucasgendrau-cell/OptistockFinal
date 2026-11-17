package com.messaging_service.controller;

import com.messaging_service.client.dto.UserSummary;
import com.messaging_service.dto.ConversationSummary;
import com.messaging_service.dto.SendMessageRequest;
import com.messaging_service.model.Message;
import com.messaging_service.model.Role;
import com.messaging_service.service.MessagingService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/messages")
public class MessagingController {

    private final MessagingService messagingService;

    public MessagingController(MessagingService messagingService) {
        this.messagingService = messagingService;
    }

    @PostMapping
    public ResponseEntity<Message> send(@Valid @RequestBody SendMessageRequest request,
                                         @AuthenticationPrincipal Jwt jwt) {
        Role senderRole = Role.valueOf(jwt.getClaimAsString("role"));
        Message message = messagingService.sendMessage(jwt.getSubject(), senderRole, request);
        return ResponseEntity.status(201).body(message);
    }

    @GetMapping("/conversations")
    public ResponseEntity<List<ConversationSummary>> getConversations(@AuthenticationPrincipal Jwt jwt) {
        return ResponseEntity.ok(messagingService.getConversationSummariesFor(jwt.getSubject()));
    }

    /** Liste des destinataires autorises pour l'utilisateur connecte (matrice des contacts). */
    @GetMapping("/contacts")
    public ResponseEntity<List<UserSummary>> getContacts(@AuthenticationPrincipal Jwt jwt) {
        Role role = Role.valueOf(jwt.getClaimAsString("role"));
        return ResponseEntity.ok(messagingService.getAllowedContacts(jwt.getSubject(), role));
    }

    @GetMapping("/conversations/{id}")
    public ResponseEntity<List<Message>> getMessages(@PathVariable Long id, @AuthenticationPrincipal Jwt jwt) {
        return ResponseEntity.ok(messagingService.getMessages(id, jwt.getSubject()));
    }
}
