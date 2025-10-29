package com.gamesup;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;

/**
 * Classe principale de l'application GamesUP.
 *
 * @SpringBootApplication : Active l'auto-configuration Spring Boot
 * @EnableJpaAuditing : Active l'audit JPA pour @CreationTimestamp et @UpdateTimestamp
 */
@SpringBootApplication
@EnableJpaAuditing
public class GamesUpApplication {

    public static void main(String[] args) {
        SpringApplication.run(GamesUpApplication.class, args);
    }
}
