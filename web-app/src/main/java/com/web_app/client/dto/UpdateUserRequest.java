package com.web_app.client.dto;

/** password vide = mot de passe inchange. */
public record UpdateUserRequest(String email, String role, Long fournisseurRefId, String password) {
}
