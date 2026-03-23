package com.taxcompliance.taxservice.config;

import com.taxcompliance.taxservice.entities.Rule;
import com.taxcompliance.taxservice.entities.User;
import com.taxcompliance.taxservice.repositories.RuleRepository;
import com.taxcompliance.taxservice.repositories.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Set;

@Configuration
public class DataInitializer {

    @Bean
    public CommandLineRunner initData(UserRepository userRepository, 
                                     RuleRepository ruleRepository, 
                                     PasswordEncoder passwordEncoder) {
        return args -> {
            if (userRepository.findByUsername("admin").isEmpty()) {
                userRepository.save(User.builder()
                        .username("admin")
                        .password(passwordEncoder.encode("admin123"))
                        .enabled(true)
                        .roles(Set.of("ADMIN"))
                        .build());
            }

            if (ruleRepository.count() == 0) {
                ruleRepository.save(Rule.builder()
                        .ruleName("HIGH_VALUE_TRANSACTION_RULE")
                        .enabled(true)
                        .configJson("{\"threshold\": 10000}")
                        .build());

                ruleRepository.save(Rule.builder()
                        .ruleName("REFUND_VALIDATION_RULE")
                        .enabled(true)
                        .configJson("{}")
                        .build());

                ruleRepository.save(Rule.builder()
                        .ruleName("GST_SLAB_VIOLATION_RULE")
                        .enabled(true)
                        .configJson("{\"slabs\": [{\"threshold\": 5000, \"minRate\": 0.18}, {\"threshold\": 1000, \"minRate\": 0.12}]}")
                        .build());
            }
        };
    }
}
