package io.github.maxim.config;

import io.github.maxim.dto.AppSettingsProperties;
import liquibase.integration.spring.SpringLiquibase;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.InjectionPoint;
import org.springframework.beans.factory.config.ConfigurableListableBeanFactory;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;
import org.springframework.context.annotation.DependsOn;
import org.springframework.context.annotation.PropertySource;
import org.springframework.context.annotation.Scope;
import org.springframework.dao.annotation.PersistenceExceptionTranslationPostProcessor;
import org.springframework.jdbc.datasource.DriverManagerDataSource;
import org.springframework.orm.jpa.JpaTransactionManager;
import org.springframework.orm.jpa.LocalContainerEntityManagerFactoryBean;
import org.springframework.orm.jpa.hibernate.SpringBeanContainer;
import org.springframework.orm.jpa.vendor.HibernateJpaVendorAdapter;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.annotation.EnableTransactionManagement;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.SerializationFeature;
import tools.jackson.databind.json.JsonMapper;

import jakarta.persistence.EntityManagerFactory;
import javax.sql.DataSource;
import java.util.Properties;

@Configuration
@Import(KafkaConfig.class)
@ComponentScan(basePackages = {
        "io.github.maxim.service",
        "io.github.maxim.repository",
        "io.github.maxim.security",
        "io.github.maxim.util",
        "io.github.maxim.exception",
        "io.github.maxim.dto.mapper"
})
@EnableTransactionManagement
@PropertySource(value = "classpath:application.properties", encoding = "UTF-8")
public class HibernateConfig {

    private final AppSettingsProperties appSettingsProperties;

    public HibernateConfig(AppSettingsProperties appSettingsProperties) {
        this.appSettingsProperties = appSettingsProperties;
    }


    @Bean
    public DataSource dataSource() {
        DriverManagerDataSource dataSource = new DriverManagerDataSource();
        dataSource.setDriverClassName(appSettingsProperties.databaseDriver());
        dataSource.setUrl(appSettingsProperties.databaseUrl());
        dataSource.setUsername(appSettingsProperties.databaseUsername());
        dataSource.setPassword(appSettingsProperties.databasePassword());
        return dataSource;
    }

    @Bean
    @DependsOn("liquibase")
    public LocalContainerEntityManagerFactoryBean entityManagerFactory(
            DataSource dataSource, ConfigurableListableBeanFactory beanFactory) {
        LocalContainerEntityManagerFactoryBean entityManagerFactory = new LocalContainerEntityManagerFactoryBean();
        entityManagerFactory.setDataSource(dataSource);
        entityManagerFactory.setPackagesToScan("io.github.maxim.entity");
        entityManagerFactory.setJpaVendorAdapter(new HibernateJpaVendorAdapter());
        Properties properties = getHibernateProperties();
        properties.put("hibernate.resource.beans.container", new SpringBeanContainer(beanFactory));
        entityManagerFactory.setJpaProperties(properties);
        return entityManagerFactory;
    }

    private Properties getHibernateProperties() {
        Properties properties = new Properties();
        properties.setProperty("hibernate.dialect", appSettingsProperties.hibernateDialect());
        properties.setProperty("hibernate.show_sql", appSettingsProperties.hibernateShowSql());
        properties.setProperty("hibernate.hbm2ddl.auto", appSettingsProperties.hibernateHbm2DdlAuto());
        return properties;
    }

    @Bean
    public PlatformTransactionManager transactionManager(EntityManagerFactory entityManagerFactory) {
        return new JpaTransactionManager(entityManagerFactory);
    }

    @Bean
    public ObjectMapper objectMapper() {
        return JsonMapper.builder()
                .enable(SerializationFeature.INDENT_OUTPUT)
                .build();
    }

    @Bean
    public SpringLiquibase liquibase(DataSource dataSource) {
        SpringLiquibase liquibase = new SpringLiquibase();
        liquibase.setChangeLog(appSettingsProperties.changeLogFile());
        liquibase.setDataSource(dataSource);

        liquibase.setShouldRun(true);
        liquibase.setDropFirst(false);
        liquibase.setClearCheckSums(false);
        liquibase.setDatabaseChangeLogTable("databasechangelog");
        liquibase.setDatabaseChangeLogLockTable("databasechangeloglock");

        java.util.Map<String, String> params = new java.util.HashMap<>();
        params.put("duplicateFileMode", "WARN");
        liquibase.setChangeLogParameters(params);

        return liquibase;
    }

    @Bean
    @Scope("prototype")
    public Logger logger(InjectionPoint injectionPoint) {
        return LoggerFactory.getLogger(
                injectionPoint.getMethodParameter() != null
                        ? injectionPoint.getMethodParameter().getContainingClass()
                        : injectionPoint.getMember().getDeclaringClass()
        );
    }

    @Bean
    public static PersistenceExceptionTranslationPostProcessor exceptionTranslation() {
        return new PersistenceExceptionTranslationPostProcessor();
    }
}
