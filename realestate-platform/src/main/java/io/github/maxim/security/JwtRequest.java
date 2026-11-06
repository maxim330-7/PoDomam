package io.github.maxim.security;

import lombok.Data;

@Data
public class JwtRequest {
    private String name;
    private String password;
}
