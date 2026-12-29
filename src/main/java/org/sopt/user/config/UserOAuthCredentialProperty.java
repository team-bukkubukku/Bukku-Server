package org.sopt.user.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "member.oauth-credential")
public record UserOAuthCredentialProperty(
	String encryptionKey
) {
}
