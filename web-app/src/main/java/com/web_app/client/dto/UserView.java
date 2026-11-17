package com.web_app.client.dto;

public record UserView(Long id, String username, String email, String role, boolean enabled, Long fournisseurRefId) {
}
