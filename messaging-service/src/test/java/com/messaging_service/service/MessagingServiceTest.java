package com.messaging_service.service;

import com.messaging_service.client.AuthServiceClient;
import com.messaging_service.client.dto.UserSummary;
import com.messaging_service.dto.SendMessageRequest;
import com.messaging_service.exception.ForbiddenContactException;
import com.messaging_service.model.Conversation;
import com.messaging_service.model.Message;
import com.messaging_service.model.Role;
import com.messaging_service.repository.ConversationRepository;
import com.messaging_service.repository.MessageRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Verifie la matrice de contacts EXACTEMENT comme demandee dans le cahier :
 * EMPLOYE <-> MANAGER uniquement, FOURNISSEUR <-> MANAGER/ADMIN uniquement.
 */
@ExtendWith(MockitoExtension.class)
class MessagingServiceTest {

    @Mock
    private ConversationRepository conversationRepository;
    @Mock
    private MessageRepository messageRepository;
    @Mock
    private AuthServiceClient authServiceClient;

    @InjectMocks
    private MessagingService messagingService;

    @Test
    void employe_canMessageManager() {
        when(authServiceClient.getUser("j.dupont")).thenReturn(new UserSummary("j.dupont", "MANAGER"));
        when(conversationRepository.findByUser1UsernameAndUser2Username("e.martin", "j.dupont"))
                .thenReturn(Optional.empty());
        when(conversationRepository.save(any(Conversation.class))).thenAnswer(inv -> inv.getArgument(0));
        when(messageRepository.save(any(Message.class))).thenAnswer(inv -> inv.getArgument(0));

        Message message = messagingService.sendMessage("e.martin", Role.EMPLOYE,
                new SendMessageRequest("j.dupont", "Bonjour"));

        assertThat(message.getSenderUsername()).isEqualTo("e.martin");
    }

    @Test
    void employe_cannotMessageFournisseur() {
        when(authServiceClient.getUser("ferronor")).thenReturn(new UserSummary("ferronor", "FOURNISSEUR"));

        assertThatThrownBy(() -> messagingService.sendMessage("e.martin", Role.EMPLOYE,
                new SendMessageRequest("ferronor", "Bonjour")))
                .isInstanceOf(ForbiddenContactException.class);
    }

    @Test
    void employe_cannotMessageAdmin() {
        when(authServiceClient.getUser("a.roche")).thenReturn(new UserSummary("a.roche", "ADMIN"));

        assertThatThrownBy(() -> messagingService.sendMessage("e.martin", Role.EMPLOYE,
                new SendMessageRequest("a.roche", "Bonjour")))
                .isInstanceOf(ForbiddenContactException.class);
    }

    @Test
    void fournisseur_canMessageManager() {
        when(authServiceClient.getUser("j.dupont")).thenReturn(new UserSummary("j.dupont", "MANAGER"));
        when(conversationRepository.findByUser1UsernameAndUser2Username("ferronor", "j.dupont"))
                .thenReturn(Optional.empty());
        when(conversationRepository.save(any(Conversation.class))).thenAnswer(inv -> inv.getArgument(0));
        when(messageRepository.save(any(Message.class))).thenAnswer(inv -> inv.getArgument(0));

        Message message = messagingService.sendMessage("ferronor", Role.FOURNISSEUR,
                new SendMessageRequest("j.dupont", "Commande expediee"));

        assertThat(message.getContent()).isEqualTo("Commande expediee");
    }

    @Test
    void fournisseur_cannotMessageEmploye() {
        when(authServiceClient.getUser("e.martin")).thenReturn(new UserSummary("e.martin", "EMPLOYE"));

        assertThatThrownBy(() -> messagingService.sendMessage("ferronor", Role.FOURNISSEUR,
                new SendMessageRequest("e.martin", "Bonjour")))
                .isInstanceOf(ForbiddenContactException.class);
    }

    @Test
    void cannotSendMessageToSelf() {
        assertThatThrownBy(() -> messagingService.sendMessage("j.dupont", Role.MANAGER,
                new SendMessageRequest("j.dupont", "Test")))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void conversation_isReused_regardlessOfWhoWritesFirst() {
        Conversation existing = new Conversation();
        existing.setId(1L);
        existing.setUser1Username("e.martin");
        existing.setUser2Username("j.dupont");

        when(authServiceClient.getUser("e.martin")).thenReturn(new UserSummary("e.martin", "EMPLOYE"));
        when(conversationRepository.findByUser1UsernameAndUser2Username("e.martin", "j.dupont"))
                .thenReturn(Optional.of(existing));
        when(messageRepository.save(any(Message.class))).thenAnswer(inv -> inv.getArgument(0));

        messagingService.sendMessage("j.dupont", Role.MANAGER, new SendMessageRequest("e.martin", "Reponse"));

        verify(conversationRepository, never()).save(any());
    }

    @Test
    void getMessages_rejected_whenRequesterIsNotAParticipant() {
        Conversation conversation = new Conversation();
        conversation.setId(1L);
        conversation.setUser1Username("e.martin");
        conversation.setUser2Username("j.dupont");

        when(conversationRepository.findById(1L)).thenReturn(Optional.of(conversation));

        assertThatThrownBy(() -> messagingService.getMessages(1L, "quelqu.un.dautre"))
                .isInstanceOf(ForbiddenContactException.class);
    }

    @Test
    void getMessages_allowed_forParticipant() {
        Conversation conversation = new Conversation();
        conversation.setId(1L);
        conversation.setUser1Username("e.martin");
        conversation.setUser2Username("j.dupont");

        when(conversationRepository.findById(1L)).thenReturn(Optional.of(conversation));
        when(messageRepository.findByConversationIdOrderBySentAtAsc(1L)).thenReturn(List.of());

        assertThat(messagingService.getMessages(1L, "j.dupont")).isEmpty();
    }
}
