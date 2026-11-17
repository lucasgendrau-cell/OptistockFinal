package com.web_app.controller;

import com.web_app.client.MessagingClient;
import com.web_app.client.dto.ConversationView;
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

import java.util.List;

/**
 * Messagerie interne 1-a-1. La liste des destinataires proposes vient de
 * messaging-service (/contacts), qui applique la matrice des roles : le front
 * ne connait pas les regles, il affiche seulement ce qui est autorise.
 */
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
        fillCommon(model);
        return "messages";
    }

    @GetMapping("/{id}")
    public String thread(@PathVariable Long id, Model model) {
        // Lire d'abord : l'ouverture marque les messages comme lus, la liste
        // chargee ensuite a donc des compteurs a jour.
        model.addAttribute("thread", messagingClient.getMessages(id));
        model.addAttribute("activeConversationId", id);
        List<ConversationView> conversations = fillCommon(model);
        conversations.stream().filter(c -> c.id().equals(id)).findFirst()
                .ifPresent(c -> model.addAttribute("activeContact", c.otherUsername()));
        return "messages";
    }

    @PostMapping
    public String send(@RequestParam String recipientUsername, @RequestParam String content,
                       @RequestParam(required = false) Long conversationId,
                       RedirectAttributes ra) {
        try {
            var message = messagingClient.send(new SendMessageRequest(recipientUsername, content));
            Long target = message != null && message.conversation() != null ? message.conversation().id() : conversationId;
            if (target != null) {
                return "redirect:/messages/" + target;
            }
        } catch (FeignException ex) {
            // Typiquement 403 : la matrice des contacts refuse cette combinaison de roles.
            ra.addFlashAttribute("error", errorMessageExtractor.extract(ex));
            if (conversationId != null) {
                return "redirect:/messages/" + conversationId;
            }
        }
        return "redirect:/messages";
    }

    private List<ConversationView> fillCommon(Model model) {
        List<ConversationView> conversations = messagingClient.getConversations();
        model.addAttribute("conversations", conversations);
        try {
            model.addAttribute("contacts", messagingClient.getContacts());
        } catch (FeignException ex) {
            // La lecture des conversations reste possible meme si l'annuaire ne repond pas.
            model.addAttribute("contacts", List.of());
            model.addAttribute("info", "Liste des destinataires momentanément indisponible, réessayez dans quelques secondes.");
        }
        return conversations;
    }
}
