package com.auth_service.dto;

import com.auth_service.model.Role;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * Modification d'un compte par un ADMIN. Le username n'est pas modifiable
 * (il sert de cle fonctionnelle dans les autres services : mouvements,
 * messagerie, audit). Le mot de passe est optionnel : vide = inchange.
 */
public record UpdateUserRequest(
        @NotBlank(message = "L'email est obligatoire")
        @Email(message = "Email invalide")
        String email,

        @NotNull(message = "Le role est obligatoire")
        Role role,

        Long fournisseurRefId,

        @Size(max = 100)
        String password
) {
}
