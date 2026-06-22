package org.zighinetto.springbatch;

import org.springframework.batch.core.configuration.annotation.EnableJdbcJobRepository;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

@SpringBootApplication
@EnableJdbcJobRepository
@EnableJpaRepositories
public class SpringbatchIssue50797Application {

    public static void main(String[] args) {
        SpringApplication.run(SpringbatchIssue50797Application.class, args);
    }
}

