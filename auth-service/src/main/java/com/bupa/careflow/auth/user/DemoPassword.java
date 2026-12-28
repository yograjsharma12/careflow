package com.bupa.careflow.auth.user;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/** Replaces the well-known demo password when the app is put online. Off on a laptop. */
@Component
@ConditionalOnProperty("careflow.demo-password")
public class DemoPassword implements ApplicationRunner {

    private final AppUserRepository users;
    private final PasswordEncoder passwordEncoder;
    private final String password;

    public DemoPassword(AppUserRepository users, PasswordEncoder passwordEncoder,
                        @Value("${careflow.demo-password}") String password) {
        this.users = users;
        this.passwordEncoder = passwordEncoder;
        this.password = password;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        users.findByEmailEndingWith("@careflow.demo")
                .forEach(user -> user.changePasswordHash(passwordEncoder.encode(password)));
    }
}
