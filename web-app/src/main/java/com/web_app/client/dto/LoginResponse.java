package com.web_app.client.dto;

public record LoginResponse(String token, String username, String role) {
}
