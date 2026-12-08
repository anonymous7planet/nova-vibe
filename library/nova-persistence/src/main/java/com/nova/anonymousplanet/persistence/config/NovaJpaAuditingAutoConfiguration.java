package com.nova.anonymousplanet.persistence.config;

import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;

/**
 * BaseEntity의 @CreatedDate / @LastModifiedDate가 동작하도록 JPA Auditing을 켠다.
 */
@AutoConfiguration
@EnableJpaAuditing
public class NovaJpaAuditingAutoConfiguration {
}
