package com.web_app.client;

import com.web_app.client.dto.ContactView;
import com.web_app.client.dto.ConversationView;
import com.web_app.client.dto.MessageView;
import com.web_app.client.dto.SendMessageRequest;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.List;

@FeignClient(name = "GATEWAY", contextId = "messagingClient", path = "/api/messages")
public interface MessagingClient {

    @PostMapping
    MessageView send(@RequestBody SendMessageRequest request);

    @GetMapping("/conversations")
    List<ConversationView> getConversations();

    @GetMapping("/conversations/{id}")
    List<MessageView> getMessages(@PathVariable("id") Long id);

    /** Destinataires autorises pour l'utilisateur connecte (matrice appliquee par messaging-service). */
    @GetMapping("/contacts")
    List<ContactView> getContacts();
}
