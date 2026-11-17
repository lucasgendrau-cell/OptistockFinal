package com.auth_service.service;

import com.auth_service.dto.CreateUserRequest;
import com.auth_service.dto.UpdateUserRequest;
import com.auth_service.dto.UserView;
import com.auth_service.exception.UserAlreadyExistsException;
import com.auth_service.exception.UserNotFoundException;
import com.auth_service.model.Role;
import com.auth_service.model.User;
import com.auth_service.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UserManagementServiceTest {

    @Mock
    private UserRepository userRepository;
    @Mock
    private PasswordEncoder passwordEncoder;
    @InjectMocks
    private UserManagementService service;

    private static User user(long id, String username, Role role) {
        User user = new User();
        user.setId(id);
        user.setUsername(username);
        user.setEmail(username + "@optistock.local");
        user.setRole(role);
        user.setEnabled(true);
        return user;
    }

    @Test
    void create_hashesPassword_andNeverExposesIt() {
        when(userRepository.findByUsername("j.dupont")).thenReturn(Optional.empty());
        when(userRepository.findByEmail("jd@x.fr")).thenReturn(Optional.empty());
        when(passwordEncoder.encode("secret1")).thenReturn("$2a$hash");
        when(userRepository.save(any(User.class))).thenAnswer(inv -> inv.getArgument(0));

        UserView view = service.createUser(new CreateUserRequest("j.dupont", "jd@x.fr", "secret1", Role.EMPLOYE, null));

        assertThat(view.username()).isEqualTo("j.dupont");
        assertThat(view.toString()).doesNotContain("secret1").doesNotContain("$2a$hash");
    }

    @Test
    void create_rejectsDuplicateUsername() {
        when(userRepository.findByUsername("admin")).thenReturn(Optional.of(user(1, "admin", Role.ADMIN)));

        assertThatThrownBy(() -> service.createUser(new CreateUserRequest("admin", "a@x.fr", "secret1", Role.ADMIN, null)))
                .isInstanceOf(UserAlreadyExistsException.class);
        verify(userRepository, never()).save(any());
    }

    @Test
    void create_supplierAccount_requiresSupplierLink() {
        when(userRepository.findByUsername("f1")).thenReturn(Optional.empty());
        when(userRepository.findByEmail("f1@x.fr")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.createUser(new CreateUserRequest("f1", "f1@x.fr", "secret1", Role.FOURNISSEUR, null)))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void create_nonSupplier_cannotBeLinkedToSupplier() {
        when(userRepository.findByUsername("m1")).thenReturn(Optional.empty());
        when(userRepository.findByEmail("m1@x.fr")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.createUser(new CreateUserRequest("m1", "m1@x.fr", "secret1", Role.MANAGER, 4L)))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void update_keepsPassword_whenBlank() {
        User existing = user(2, "manager", Role.MANAGER);
        existing.setPassword("old-hash");
        when(userRepository.findById(2L)).thenReturn(Optional.of(existing));
        when(userRepository.findByEmail("new@x.fr")).thenReturn(Optional.empty());
        when(userRepository.save(any(User.class))).thenAnswer(inv -> inv.getArgument(0));

        service.updateUser(2L, new UpdateUserRequest("new@x.fr", Role.ADMIN, null, ""));

        assertThat(existing.getPassword()).isEqualTo("old-hash");
        assertThat(existing.getRole()).isEqualTo(Role.ADMIN);
        assertThat(existing.getEmail()).isEqualTo("new@x.fr");
    }

    @Test
    void delete_ownAccount_isForbidden() {
        when(userRepository.findById(1L)).thenReturn(Optional.of(user(1, "admin", Role.ADMIN)));

        assertThatThrownBy(() -> service.deleteUser(1L, "admin"))
                .isInstanceOf(IllegalArgumentException.class);
        verify(userRepository, never()).delete(any());
    }

    @Test
    void disable_ownAccount_isForbidden() {
        when(userRepository.findById(1L)).thenReturn(Optional.of(user(1, "admin", Role.ADMIN)));

        assertThatThrownBy(() -> service.setEnabled(1L, false, "admin"))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void getUser_unknownId_throwsNotFound() {
        when(userRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.getUser(99L)).isInstanceOf(UserNotFoundException.class);
    }
}
