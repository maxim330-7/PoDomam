package io.github.maxim.dto;


public record AppSettingsProperties(
        String databaseDriver,
        String databaseUrl,
        String databaseUsername,
        String databasePassword,
        String changeLogFile,
        String hibernateDialect,
        String hibernateShowSql,
        String hibernateHbm2DdlAuto,
        long jwtLifetime,
        String secretString
){
}
