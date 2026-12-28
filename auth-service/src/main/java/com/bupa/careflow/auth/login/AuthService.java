package com.bupa.careflow.auth.login;

import com.bupa.careflow.auth.login.dto.LoginRequest;
import com.bupa.careflow.auth.login.dto.LoginResponse;
import com.bupa.careflow.auth.token.TokenService;
import com.bupa.careflow.auth.user.AppUser;
import com.bupa.careflow.auth.user.AppUserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class AuthService {

    private final AppUserRepository users;
    private final PasswordEncoder passwordEncoder;
    private final TokenService tokenService;
    private final LoginLimiter loginLimiter;
    private final String unusedHash;

    public AuthService(AppUserRepository users, PasswordEncoder passwordEncoder, TokenService tokenService,
                       LoginLimiter loginLimiter) {
        this.users = users;
        this.passwordEncoder = passwordEncoder;
        this.tokenService = tokenService;
        this.loginLimiter = loginLimiter;
        this.unusedHash = passwordEncoder.encode("nobody has this password");
    }

    public LoginResponse login(LoginRequest request) {
        loginLimiter.requireAllowed(request.email());

        Optional<AppUser> user = users.findByEmail(request.email());
        // Always compare with some hash. Otherwise an unknown email would answer faster and give itself away.
        String hash = user.map(AppUser::getPasswordHash).orElse(unusedHash);
        boolean passwordMatches = passwordEncoder.matches(request.password(), hash);

        if (user.isEmpty() || !passwordMatches) {
            loginLimiter.failed(request.email());
            throw new BadLoginException();
        }
        loginLimiter.succeeded(request.email());
        return new LoginResponse(tokenService.create(user.get()), tokenService.lifetimeInSeconds(),
                user.get().getName(), user.get().getRole());
    }
}
