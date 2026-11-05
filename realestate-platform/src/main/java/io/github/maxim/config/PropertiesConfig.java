package io.github.maxim.config;


import io.github.maxim.dto.AppSettingsProperties;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.PropertySource;
import org.springframework.context.support.PropertySourcesPlaceholderConfigurer;
import org.springframework.stereotype.Component;

@Configuration
@Component
@PropertySource(value = "classpath:application.properties", encoding = "UTF-8")
public class PropertiesConfig {

    @Bean
    public static PropertySourcesPlaceholderConfigurer propertySourcesPlaceholderConfigurer() {
        return new PropertySourcesPlaceholderConfigurer();
    }

    @Bean
    public AppSettingsProperties properties(
            @Value("${db.driver}") String databaseDriver,
            @Value("${db.url}") String databaseUrl,
            @Value("${db.username}") String databaseUsername,
            @Value("${db.password}") String databasePassword,
            @Value("${changeLogFile}") String changeLogFile,
            @Value("${hibernate.dialect}") String hibernateDialect,
            @Value("${hibernate.show_sql}") String hibernateShowSql,
            @Value("${hibernate.hbm2ddl.auto}") String hibernateHbm2DdlAuto,
            @Value("${jwt.lifetime}") long jwtLifetime,
            @Value("${jwt.secret}") String secretString
    ){
        return new AppSettingsProperties(
                databaseDriver,
                databaseUrl,
                databaseUsername,
                databasePassword,
                changeLogFile,
                hibernateDialect,
                hibernateShowSql,
                hibernateHbm2DdlAuto,
                jwtLifetime,
                secretString);
    }
}
