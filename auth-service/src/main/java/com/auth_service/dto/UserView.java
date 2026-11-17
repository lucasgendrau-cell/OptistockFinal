package com.auth_service.dto;

import com.auth_service.model.User;

/** Vue d'un compte pour le panel admin. Ne contient JAMAIS le mot de passe (meme hache). */
public record UserView(
        Long id,
        String username,
        String email,
        String role,
        boolean enabled,
        Long fournisseurRefId
) {
    public static UserView from(User user) {
        return new UserView(user.getId(), user.getUsername(), user.getEmail(),
                user.getRole().name(), user.isEnabled(), user.getFournisseurRefId());
    }
}
