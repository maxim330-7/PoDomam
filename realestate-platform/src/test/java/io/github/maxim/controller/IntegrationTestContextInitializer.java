package io.github.maxim.controller;

import io.github.maxim.dto.AppSettingsProperties;
import org.springframework.context.ApplicationContextInitializer;
import org.springframework.context.ConfigurableApplicationContext;

public class IntegrationTestContextInitializer
        implements ApplicationContextInitializer<ConfigurableApplicationContext> {
    @Override
    public void initialize(ConfigurableApplicationContext applicationContext) {
        AppSettingsProperties settings = new AppSettingsProperties(
                "org.h2.Driver",
                "jdbc:h2:mem:ignored-by-test-jpa-config",
                "sa",
                "",
                "classpath:db/changelogs/changelog.xml",
                "org.hibernate.dialect.H2Dialect",
                "false",
                "create-drop",
                1_800_000L,
                "integration-test-secret-key-that-is-at-least-thirty-two-bytes-long");
        applicationContext.getBeanFactory().registerSingleton("appSettingsProperties", settings);
    }
}
