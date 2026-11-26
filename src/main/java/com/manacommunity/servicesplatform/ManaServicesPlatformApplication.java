package com.manacommunity.servicesplatform;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.context.annotation.Bean;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import com.manacommunity.common.util.SecurityErrorWriter;

@SpringBootApplication(scanBasePackages = {"com.manacommunity.servicesplatform"})
@EntityScan(basePackages = {"com.manacommunity.servicesplatform.domain"})
@EnableJpaRepositories(basePackages = {"com.manacommunity.servicesplatform.repository"})
public class ManaServicesPlatformApplication {

    @Bean
    public SecurityErrorWriter securityErrorWriter() {
        return new SecurityErrorWriter();
    }

    public static void main(String[] args) {
        SpringApplication.run(ManaServicesPlatformApplication.class, args);
    }
}
