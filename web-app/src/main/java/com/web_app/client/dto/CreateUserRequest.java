package com.web_app.client.dto;

public record CreateUserRequest(String username, String email, String password, String role, Long fournisseurRefId) {
}
