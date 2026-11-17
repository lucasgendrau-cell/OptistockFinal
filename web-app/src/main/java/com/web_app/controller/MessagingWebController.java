package com.web_app.controller;

import com.web_app.client.MessagingClient;
import com.web_app.client.dto.SendMessageRequest;
import com.web_app.util.FeignErrorMessageExtractor;
import feign.FeignException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/messages")
public class MessagingWebController {

    private final MessagingClient messagingClient;
    private final FeignErrorMessageExtractor errorMessageExtractor;

    public MessagingWebController(MessagingClient messagingClient, FeignErrorMessageExtractor errorMessageExtractor) {
        this.messagingClient = messagingClient;
        this.errorMessageExtractor = errorMessageExtractor;
    }

    @GetMapping
    public String conversations(Model model) {
        model.addAttribute("conversations", messagingClient.getConversations());
        return "messages";
    }

    @GetMapping("/{id}")
    public String thread(@PathVariable Long id, Model model) {
        model.addAttribute("conversations", messagingClient.getConversations());
        model.addAttribute("activeConversationId", id);
        model.addAttribute("thread", messagingClient.getMessages(id));
        return "messages";
    }

    @PostMapping
    public String send(@RequestParam String recipientUsername,
                        @RequestParam String content,
                        RedirectAttributes redirectAttributes) {
        try {
            messagingClient.send(new SendMessageRequest(recipientUsername, content));
        } catch (FeignException ex) {
            // Typiquement un 403 : la matrice de contacts (cf. messaging-service)
            // refuse cette combinaison de roles.
            redirectAttributes.addFlashAttribute("error", errorMessageExtractor.extract(ex));
        }
        return "redirect:/messages";
    }
}
