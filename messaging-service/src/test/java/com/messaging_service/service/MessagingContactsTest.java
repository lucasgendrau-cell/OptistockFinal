package com.messaging_service.service;

import com.messaging_service.client.AuthServiceClient;
import com.messaging_service.client.dto.UserSummary;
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

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class MessagingContactsTest {

    @Mock
    private ConversationRepository conversationRepository;
    @Mock
    private MessageRepository messageRepository;
    @Mock
    private AuthServiceClient authServiceClient;
    @InjectMocks
    private MessagingService messagingService;

    private static final List<UserSummary> DIRECTORY = List.of(
            new UserSummary("admin", "ADMIN"), new UserSummary("manager", "MANAGER"),
            new UserSummary("employe", "EMPLOYE"), new UserSummary("fournisseur", "FOURNISSEUR"));

    @Test
    void employe_canOnlySeeManagers() {
        when(authServiceClient.getDirectory()).thenReturn(DIRECTORY);

        assertThat(messagingService.getAllowedContacts("employe", Role.EMPLOYE))
                .extracting(UserSummary::username).containsExactly("manager");
    }

    @Test
    void fournisseur_seesManagersAndAdmins_neverEmployees() {
        when(authServiceClient.getDirectory()).thenReturn(DIRECTORY);

        assertThat(messagingService.getAllowedContacts("fournisseur", Role.FOURNISSEUR))
                .extracting(UserSummary::username).containsExactlyInAnyOrder("admin", "manager");
    }

    @Test
    void manager_neverSeesHimself() {
        when(authServiceClient.getDirectory()).thenReturn(DIRECTORY);

        assertThat(messagingService.getAllowedContacts("manager", Role.MANAGER))
                .extracting(UserSummary::username).doesNotContain("manager");
    }

    @Test
    void openingConversation_marksReceivedMessagesAsRead() {
        Conversation conversation = new Conversation();
        conversation.setId(1L);
        conversation.setUser1Username("employe");
        conversation.setUser2Username("manager");
        Message received = message("manager", false);
        Message sent = message("employe", false);
        when(conversationRepository.findById(1L)).thenReturn(Optional.of(conversation));
        when(messageRepository.findByConversationIdOrderBySentAtAsc(1L)).thenReturn(List.of(received, sent));

        messagingService.getMessages(1L, "employe");

        assertThat(received.isRead()).isTrue();
        assertThat(sent.isRead()).isFalse(); // mes propres messages ne deviennent pas "lus" par moi
        verify(messageRepository).saveAll(List.of(received));
    }

    @Test
    void openingConversation_withoutUnread_doesNotWrite() {
        Conversation conversation = new Conversation();
        conversation.setId(1L);
        conversation.setUser1Username("employe");
        conversation.setUser2Username("manager");
        when(conversationRepository.findById(1L)).thenReturn(Optional.of(conversation));
        when(messageRepository.findByConversationIdOrderBySentAtAsc(1L)).thenReturn(List.of(message("manager", true)));

        messagingService.getMessages(1L, "employe");

        verify(messageRepository, never()).saveAll(anyList());
    }

    private static Message message(String sender, boolean read) {
        Message message = new Message();
        message.setSenderUsername(sender);
        message.setRead(read);
        message.setContent("x");
        message.setSentAt(LocalDateTime.now());
        return message;
    }
}
