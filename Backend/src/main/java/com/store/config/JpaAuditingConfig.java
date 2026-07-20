package com.store.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;

/**
 * Configuration to enable JPA auditing
 * Activates @CreatedDate and @LastModifiedDate annotations
 */
@Configuration
@EnableJpaAuditing
public class JpaAuditingConfig {
    // Auditing is now enabled application-wide
}
