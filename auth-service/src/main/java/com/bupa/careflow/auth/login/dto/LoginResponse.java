package com.bupa.careflow.auth.login.dto;

import com.bupa.careflow.auth.user.Role;

public record LoginResponse(String token, long expiresInSeconds, String name, Role role) {
}
