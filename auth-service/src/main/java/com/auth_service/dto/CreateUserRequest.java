package com.auth_service.dto;

import com.auth_service.model.Role;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * Creation d'un compte par un ADMIN (pas d'inscription publique : OptiStock
 * est un outil interne). fournisseurRefId est obligatoire si role=FOURNISSEUR
 * et interdit sinon (regle verifiee dans UserManagementService).
 */
public record CreateUserRequest(
        @NotBlank(message = "L'identifiant est obligatoire")
        @Size(min = 3, max = 50, message = "L'identifiant doit faire entre 3 et 50 caracteres")
        String username,

        @NotBlank(message = "L'email est obligatoire")
        @Email(message = "Email invalide")
        String email,

        @NotBlank(message = "Le mot de passe est obligatoire")
        @Size(min = 6, message = "Le mot de passe doit faire au moins 6 caracteres")
        String password,

        @NotNull(message = "Le role est obligatoire")
        Role role,

        Long fournisseurRefId
) {
}
