package com.onerivet.util;

import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.core.AuthorizationGrantType;
import org.springframework.security.oauth2.server.authorization.OAuth2TokenType;
import org.springframework.security.oauth2.server.authorization.token.JwtEncodingContext;
import org.springframework.security.oauth2.server.authorization.token.OAuth2TokenCustomizer;
import org.springframework.stereotype.Component;

import com.onerivet.model.entity.User;
import com.onerivet.repository.UserRepository;

@Component
public class CustomTokenCustomizer
        implements OAuth2TokenCustomizer<JwtEncodingContext> {

    private final UserRepository userRepository;

    public CustomTokenCustomizer(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    public void customize(JwtEncodingContext context) {

        if (!OAuth2TokenType.ACCESS_TOKEN.equals(
                context.getTokenType())) {
            return;
        }
        var grantType = context.getAuthorizationGrantType();

        if (!AuthorizationGrantType.AUTHORIZATION_CODE.equals(grantType)
                && !AuthorizationGrantType.REFRESH_TOKEN.equals(grantType)) {
            return;
        }

        String email = context.getPrincipal().getName();

        User user = userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new IllegalStateException("User not found"));

        context.getClaims().claims(claims -> {
            claims.put("userId", user.getId());

            claims.put(
                "roles",
                user.getRoles().stream()
                    .map(SimpleGrantedAuthority::new)
                    .toList()
            );
        });
    }
}