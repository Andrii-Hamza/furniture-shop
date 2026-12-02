package com.furnitureshop.catalogue;

import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.context.annotation.Bean;
import org.testcontainers.postgresql.PostgreSQLContainer;

/**
 * Real PostgreSQL for tests that start the Spring context. Import with {@code @Import(TestcontainersConfiguration.class)}.
 * <p>
 * The container is a bean: Spring starts it before the DataSource and stops it when the context closes.
 * {@code @ServiceConnection} makes Boot take URL, user and password from the container (random host port),
 * so {@code spring.datasource.*} from application.yml is not used. Test classes with the same configuration
 * share one cached context, therefore one container.
 */
@TestConfiguration(proxyBeanMethods = false)
public class TestcontainersConfiguration {

    @Bean
    @ServiceConnection
    PostgreSQLContainer catalogueDbContainer() {
        // Same image as catalogue-db in docker-compose.yml
        return new PostgreSQLContainer("postgres:18-trixie");
    }
}
