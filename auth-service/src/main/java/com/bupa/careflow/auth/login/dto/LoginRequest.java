package com.bupa.careflow.auth.login.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** BCrypt reads only the first 72 bytes of a password, so a longer one is refused. */
public record LoginRequest(@NotBlank String email, @NotBlank @Size(max = 72) String password) {

    /** Keeps the password out of the logs. */
    @Override
    public String toString() {
        return "LoginRequest[email=" + email + "]";
    }
}
