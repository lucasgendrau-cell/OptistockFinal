package com.auth_service.service;

import com.auth_service.dto.CreateUserRequest;
import com.auth_service.dto.UpdateUserRequest;
import com.auth_service.dto.UserView;
import com.auth_service.exception.UserAlreadyExistsException;
import com.auth_service.exception.UserNotFoundException;
import com.auth_service.model.Role;
import com.auth_service.model.User;
import com.auth_service.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Gestion des comptes (reservee a l'ADMIN, controle fait dans UserController).
 * Separee d'AuthService pour respecter le principe de responsabilite unique :
 * AuthService = authentification, UserManagementService = administration.
 */
@Service
public class UserManagementService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public UserManagementService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public UserView createUser(CreateUserRequest request) {
        if (userRepository.findByUsername(request.username()).isPresent()) {
            throw new UserAlreadyExistsException("Identifiant deja utilise : " + request.username());
        }
        if (userRepository.findByEmail(request.email()).isPresent()) {
            throw new UserAlreadyExistsException("Email deja utilise : " + request.email());
        }
        checkSupplierLink(request.role(), request.fournisseurRefId());

        User user = new User();
        user.setUsername(request.username());
        user.setEmail(request.email());
        user.setPassword(passwordEncoder.encode(request.password()));
        user.setRole(request.role());
        user.setEnabled(true);
        user.setFournisseurRefId(request.role() == Role.FOURNISSEUR ? request.fournisseurRefId() : null);
        return UserView.from(userRepository.save(user));
    }

    @Transactional(readOnly = true)
    public List<UserView> getAllUsers() {
        return userRepository.findAll().stream().map(UserView::from).toList();
    }

    @Transactional(readOnly = true)
    public UserView getUser(Long id) {
        return UserView.from(find(id));
    }

    @Transactional
    public UserView updateUser(Long id, UpdateUserRequest request) {
        User user = find(id);
        userRepository.findByEmail(request.email())
                .filter(other -> !other.getId().equals(id))
                .ifPresent(other -> {
                    throw new UserAlreadyExistsException("Email deja utilise : " + request.email());
                });
        checkSupplierLink(request.role(), request.fournisseurRefId());

        user.setEmail(request.email());
        user.setRole(request.role());
        user.setFournisseurRefId(request.role() == Role.FOURNISSEUR ? request.fournisseurRefId() : null);
        if (request.password() != null && !request.password().isBlank()) {
            if (request.password().length() < 6) {
                throw new IllegalArgumentException("Le mot de passe doit faire au moins 6 caracteres");
            }
            user.setPassword(passwordEncoder.encode(request.password()));
        }
        return UserView.from(userRepository.save(user));
    }

    @Transactional
    public UserView setEnabled(Long id, boolean enabled, String callerUsername) {
        User user = find(id);
        if (!enabled && user.getUsername().equals(callerUsername)) {
            throw new IllegalArgumentException("Vous ne pouvez pas desactiver votre propre compte");
        }
        user.setEnabled(enabled);
        return UserView.from(userRepository.save(user));
    }

    @Transactional
    public void deleteUser(Long id, String callerUsername) {
        User user = find(id);
        if (user.getUsername().equals(callerUsername)) {
            throw new IllegalArgumentException("Vous ne pouvez pas supprimer votre propre compte");
        }
        userRepository.delete(user);
    }

    private User find(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new UserNotFoundException("Utilisateur introuvable : id " + id));
    }

    /** FOURNISSEUR => fournisseurRefId obligatoire ; autre role => interdit (evite une incoherence de droits). */
    private void checkSupplierLink(Role role, Long fournisseurRefId) {
        if (role == Role.FOURNISSEUR && fournisseurRefId == null) {
            throw new IllegalArgumentException("Un compte FOURNISSEUR doit etre lie a un fournisseur (fournisseurRefId)");
        }
        if (role != Role.FOURNISSEUR && fournisseurRefId != null) {
            throw new IllegalArgumentException("Seul un compte FOURNISSEUR peut etre lie a un fournisseur");
        }
    }
}
