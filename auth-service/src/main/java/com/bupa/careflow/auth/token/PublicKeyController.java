package com.bupa.careflow.auth.token;

import com.nimbusds.jose.jwk.JWKSet;
import com.nimbusds.jose.jwk.RSAKey;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/** Gives the other services the public key, so they can check tokens by themselves. */
@RestController
public class PublicKeyController {

    private final Map<String, Object> publicKeys;

    public PublicKeyController(RSAKey signingKey) {
        this.publicKeys = new JWKSet(signingKey.toPublicJWK()).toJSONObject();
    }

    @GetMapping("/.well-known/jwks.json")
    public Map<String, Object> publicKeys() {
        return publicKeys;
    }
}
