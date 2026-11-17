package com.messaging_service.service;

import com.messaging_service.client.AuthServiceClient;
import com.messaging_service.client.dto.UserSummary;
import com.messaging_service.dto.ConversationSummary;
import com.messaging_service.dto.SendMessageRequest;
import com.messaging_service.exception.DependencyUnavailableException;
import com.messaging_service.exception.ForbiddenContactException;
import com.messaging_service.exception.ResourceNotFoundException;
import com.messaging_service.model.Conversation;
import com.messaging_service.model.Message;
import com.messaging_service.model.Role;
import com.messaging_service.repository.ConversationRepository;
import com.messaging_service.repository.MessageRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Applique reellement la matrice de contacts cote serveur (pas seulement
 * dans le prototype front) :
 *   EMPLOYE      <-> MANAGER uniquement
 *   FOURNISSEUR  <-> MANAGER ou ADMIN uniquement
 *   MANAGER      <-> EMPLOYE, FOURNISSEUR, ADMIN
 *   ADMIN        <-> MANAGER, FOURNISSEUR
 * ADMIN <-> EMPLOYE n'est volontairement pas autorise : ce point n'etait
 * pas tranche dans le cahier (voir echange precedent sur le MCD/prototype),
 * a confirmer explicitement si ce n'est pas le comportement voulu.
 */
@Service
public class MessagingService {

    private static final Map<Role, Set<Role>> ALLOWED_CONTACTS = new EnumMap<>(Role.class);

    static {
        ALLOWED_CONTACTS.put(Role.EMPLOYE, EnumSet.of(Role.MANAGER));
        ALLOWED_CONTACTS.put(Role.MANAGER, EnumSet.of(Role.EMPLOYE, Role.FOURNISSEUR, Role.ADMIN));
        ALLOWED_CONTACTS.put(Role.ADMIN, EnumSet.of(Role.MANAGER, Role.FOURNISSEUR));
        ALLOWED_CONTACTS.put(Role.FOURNISSEUR, EnumSet.of(Role.MANAGER, Role.ADMIN));
    }

    private final ConversationRepository conversationRepository;
    private final MessageRepository messageRepository;
    private final AuthServiceClient authServiceClient;

    public MessagingService(ConversationRepository conversationRepository,
                             MessageRepository messageRepository,
                             AuthServiceClient authServiceClient) {
        this.conversationRepository = conversationRepository;
        this.messageRepository = messageRepository;
        this.authServiceClient = authServiceClient;
    }

    public Message sendMessage(String senderUsername, Role senderRole, SendMessageRequest request) {
        String recipientUsername = request.recipientUsername();

        if (recipientUsername.equals(senderUsername)) {
            throw new IllegalArgumentException("Impossible de s'envoyer un message a soi-meme");
        }

        Role recipientRole = resolveRole(recipientUsername);

        if (!isContactAllowed(senderRole, recipientRole)) {
            throw new ForbiddenContactException(
                    "Un compte " + senderRole + " ne peut pas contacter un compte " + recipientRole);
        }

        Conversation conversation = findOrCreateConversation(senderUsername, recipientUsername);

        Message message = new Message();
        message.setContent(request.content());
        message.setSentAt(LocalDateTime.now());
        message.setRead(false);
        message.setConversation(conversation);
        message.setSenderUsername(senderUsername);
        return messageRepository.save(message);
    }

    public List<Conversation> getConversationsFor(String username) {
        return conversationRepository.findByUser1UsernameOrUser2Username(username, username);
    }

    /** Conversations de l'utilisateur, la plus recente en premier, avec compteur de non-lus. */
    @Transactional(readOnly = true)
    public List<ConversationSummary> getConversationSummariesFor(String username) {
        return getConversationsFor(username).stream()
                .map(conversation -> {
                    String other = conversation.getUser1Username().equals(username)
                            ? conversation.getUser2Username() : conversation.getUser1Username();
                    long unread = messageRepository.countByConversationIdAndReadFalseAndSenderUsernameNot(
                            conversation.getId(), username);
                    LocalDateTime last = messageRepository.findFirstByConversationIdOrderBySentAtDesc(conversation.getId())
                            .map(Message::getSentAt)
                            .orElse(conversation.getCreatedAt());
                    return new ConversationSummary(conversation.getId(), conversation.getUser1Username(),
                            conversation.getUser2Username(), conversation.getCreatedAt(), other, unread, last);
                })
                .sorted(Comparator.comparing(ConversationSummary::lastMessageAt,
                        Comparator.nullsLast(Comparator.reverseOrder())))
                .toList();
    }

    /**
     * Contacts que l'utilisateur a le droit de joindre selon la matrice
     * ALLOWED_CONTACTS (filtrage cote serveur : le front n'a pas a connaitre
     * les regles). Exclut l'utilisateur lui-meme.
     */
    public List<UserSummary> getAllowedContacts(String username, Role role) {
        Set<Role> allowed = ALLOWED_CONTACTS.getOrDefault(role, Set.of());
        List<UserSummary> directory;
        try {
            directory = authServiceClient.getDirectory();
        } catch (RuntimeException ex) {
            throw new DependencyUnavailableException("Annuaire des utilisateurs momentanement indisponible", ex);
        }
        return directory.stream()
                .filter(user -> !user.username().equals(username))
                .filter(user -> allowed.contains(Role.valueOf(user.role())))
                .toList();
    }

    public List<Message> getMessages(Long conversationId, String requestingUsername) {
        Conversation conversation = conversationRepository.findById(conversationId)
                .orElseThrow(() -> new ResourceNotFoundException("Conversation introuvable : " + conversationId));

        if (!isParticipant(conversation, requestingUsername)) {
            // Empeche un utilisateur de lire une conversation a laquelle il
            // ne participe pas simplement en devinant un id (IDOR).
            throw new ForbiddenContactException("Vous ne participez pas a cette conversation");
        }

        List<Message> messages = messageRepository.findByConversationIdOrderBySentAtAsc(conversationId);
        // Ouvrir une conversation marque comme lus les messages recus.
        List<Message> unread = messages.stream()
                .filter(m -> !m.isRead() && !m.getSenderUsername().equals(requestingUsername))
                .toList();
        if (!unread.isEmpty()) {
            unread.forEach(m -> m.setRead(true));
            messageRepository.saveAll(unread);
        }
        return messages;
    }

    private boolean isContactAllowed(Role a, Role b) {
        Set<Role> allowed = ALLOWED_CONTACTS.get(a);
        return allowed != null && allowed.contains(b);
    }

    private boolean isParticipant(Conversation conversation, String username) {
        return conversation.getUser1Username().equals(username)
                || conversation.getUser2Username().equals(username);
    }

    private Conversation findOrCreateConversation(String userA, String userB) {
        String first = userA.compareTo(userB) <= 0 ? userA : userB;
        String second = userA.compareTo(userB) <= 0 ? userB : userA;
        return conversationRepository.findByUser1UsernameAndUser2Username(first, second)
                .orElseGet(() -> {
                    Conversation conversation = new Conversation();
                    conversation.setUser1Username(first);
                    conversation.setUser2Username(second);
                    conversation.setCreatedAt(LocalDateTime.now());
                    return conversationRepository.save(conversation);
                });
    }

    private Role resolveRole(String username) {
        UserSummary user;
        try {
            user = authServiceClient.getUser(username);
        } catch (RuntimeException ex) {
            throw new ResourceNotFoundException("Utilisateur introuvable : " + username);
        }
        return Role.valueOf(user.role());
    }
}
